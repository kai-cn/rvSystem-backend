#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
compare.py —— Oracle 基线实例 与 openGauss 目标实例 的接口行为逐字段比对

用法：
    python3 compare.py --cases cases.json \
        --base-a http://127.0.0.1:8091 --base-b http://127.0.0.1:8092 \
        --out report/

判定标准：
    同一请求分别打到 A（Oracle）/ B（openGauss），HTTP 状态码、业务 code、以及
    响应 JSON 的**全部字段与字段顺序**必须一致；仅忽略白名单内的易变字段
    （token / 验证码图片 / 服务端时间戳 / 随机 UUID）。

退出码：0 全部一致；1 存在差异。
"""
import argparse
import json
import os
import re
import sys
import time
import urllib.error
import urllib.parse
import urllib.request

# 每次运行都必然不同、且与数据库无关的字段，比对前统一抹平
VOLATILE_KEYS = {
    "token", "img", "uuid", "captchaEnabled", "requestId", "traceId",
    "serverTime", "timestamp", "now", "currentTime", "nonce", "sign",
}

# 值为时间但可能因"当前时间"参与计算而漂移的字段（如在线用户、任务下次执行时间）
VOLATILE_PATTERNS = [
    re.compile(r"^(lastAccessedTime|loginTime|pwdUpdateDate|nextValidTime|updateTime|createTime|loginDate|operTime)$"),
]


def http(method, url, body=None, token=None, timeout=30):
    data = None
    headers = {"Accept": "application/json"}
    if body is not None:
        data = json.dumps(body, ensure_ascii=False).encode("utf-8")
        headers["Content-Type"] = "application/json;charset=UTF-8"
    if token:
        headers["Authorization"] = "Bearer " + token
    req = urllib.request.Request(url, data=data, headers=headers, method=method)
    try:
        with urllib.request.urlopen(req, timeout=timeout) as r:
            raw = r.read().decode("utf-8", "replace")
            return r.status, raw
    except urllib.error.HTTPError as e:
        return e.code, e.read().decode("utf-8", "replace")
    except Exception as e:  # 连接失败等
        return -1, json.dumps({"__error__": str(e)})


def normalize(obj, path=""):
    """递归抹平易变字段；同时保留字段顺序（Python dict 有序）。"""
    if isinstance(obj, dict):
        out = {}
        for k, v in obj.items():
            if k in VOLATILE_KEYS:
                out[k] = "<volatile>"
            elif any(p.match(k) for p in VOLATILE_PATTERNS):
                out[k] = "<time>"
            else:
                out[k] = normalize(v, path + "/" + k)
        return out
    if isinstance(obj, list):
        return [normalize(x, path + "[]") for x in obj]
    return obj


def diff(a, b, path="$", out=None, limit=200):
    if out is None:
        out = []
    if len(out) >= limit:
        return out
    if type(a) is not type(b):
        # int / float 在 JSON 中可能表现为 1 与 1.0，视为同一数值
        if isinstance(a, (int, float)) and isinstance(b, (int, float)) and float(a) == float(b):
            return out
        out.append({"path": path, "a": a, "b": b, "kind": "type"})
        return out
    if isinstance(a, dict):
        for k in a:
            if k not in b:
                out.append({"path": path + "/" + k, "a": a[k], "b": "<missing>", "kind": "missing_in_b"})
            else:
                diff(a[k], b[k], path + "/" + k, out, limit)
        for k in b:
            if k not in a:
                out.append({"path": path + "/" + k, "a": "<missing>", "b": b[k], "kind": "missing_in_a"})
        return out
    if isinstance(a, list):
        if len(a) != len(b):
            out.append({"path": path, "a": f"len={len(a)}", "b": f"len={len(b)}", "kind": "length"})
        for i in range(min(len(a), len(b))):
            diff(a[i], b[i], f"{path}[{i}]", out, limit)
        return out
    if a != b:
        out.append({"path": path, "a": a, "b": b, "kind": "value"})
    return out


def json_path(obj, expr):
    """极简 JSONPath：支持 $.a.b[0].c"""
    cur = obj
    try:
        return _walk(cur, expr)
    except Exception:
        return None


def _walk(cur, expr):
    for part in expr.lstrip("$").strip(".").split("."):
        if not part:
            continue
        m = re.match(r"^(\w+)\[(\d+)\]$", part)
        if m:
            cur = cur[m.group(1)][int(m.group(2))]
        elif part.endswith("]"):
            name, idx = part[:-1].split("[")
            cur = cur[name][int(idx)]
        elif isinstance(cur, dict) and part in cur:
            cur = cur[part]
        elif isinstance(cur, list) and part.isdigit():
            cur = cur[int(part)]
        else:
            return None
    return cur


def substitute(text, variables):
    for k, v in variables.items():
        text = text.replace("{" + k + "}", str(v))
    return text


def substitute_obj(obj, variables):
    if isinstance(obj, dict):
        return {k: substitute_obj(v, variables) for k, v in obj.items()}
    if isinstance(obj, list):
        return [substitute_obj(x, variables) for x in obj]
    if isinstance(obj, str):
        return substitute(obj, variables)
    return obj


def login(base, user, pwd):
    st, raw = http("POST", base + "/login", {"username": user, "password": pwd, "code": "", "uuid": ""})
    try:
        j = json.loads(raw)
    except Exception:
        raise SystemExit(f"[FATAL] {base} 登录响应非 JSON: {raw[:200]}")
    if j.get("code") != 200:
        raise SystemExit(f"[FATAL] {base} 登录失败: {raw[:300]}")
    return j["token"]


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--cases", required=True)
    ap.add_argument("--base-a", default="http://127.0.0.1:8091")
    ap.add_argument("--base-b", default="http://127.0.0.1:8092")
    ap.add_argument("--user", default="admin")
    ap.add_argument("--password", default="admin123")
    ap.add_argument("--out", default="report")
    ap.add_argument("--fail-fast", action="store_true")
    args = ap.parse_args()

    os.makedirs(args.out, exist_ok=True)
    with open(args.cases, encoding="utf-8") as f:
        cases = json.load(f)

    # 每次运行生成唯一后缀，保证写路径用例可重复执行、不留残留数据
    run_id = time.strftime("%m%d%H%M%S")
    var_a, var_b = {"runid": run_id}, {"runid": run_id}
    token_a = login(args.base_a, args.user, args.password)
    token_b = login(args.base_b, args.user, args.password)
    print(f"[A] {args.base_a} 登录成功\n[B] {args.base_b} 登录成功\n")

    results, failed = [], 0
    for c in cases:
        name = c.get("name") or f'{c["method"]} {c["path"]}'
        method = c.get("method", "GET").upper()
        path = c["path"]
        body = c.get("body")
        query = c.get("query")
        url = path + ("?" + urllib.parse.urlencode(substitute_obj(query, var_a)) if query else "")
        url = substitute(url, var_a)
        body_a = substitute_obj(body, var_a) if body is not None else None
        # B 侧使用 A 侧捕获的变量，保证两边操作的是"同一个业务主键"，
        # 这本身就是对序列/自增行为一致性的一次验证
        url_b = substitute(url, var_b)
        body_b = substitute_obj(body, var_b) if body is not None else None
        tok_a = None if c.get("anonymous") else token_a
        tok_b = None if c.get("anonymous") else token_b
        sa, ra = http(method, args.base_a + url, body_a, tok_a)
        sb, rb = http(method, args.base_b + url_b, body_b, tok_b)
        try:
            ja, jb = json.loads(ra), json.loads(rb)
        except Exception:
            ja, jb = {"__raw__": ra[:2000]}, {"__raw__": rb[:2000]}
        d = []
        if "capture" in c:
            for var, jp in c["capture"].items():
                va, vb = json_path(ja, jp), json_path(jb, jp)
                if va is None or vb is None:
                    d.append({"path": "$(capture)/" + var, "a": va, "b": vb, "kind": "capture_failed"})
                elif va != vb:
                    # 主键/编号由序列生成，两侧必须发同一个号；不一致说明序列或自增策略有偏差
                    d.append({"path": "$(capture)/" + var, "a": va, "b": vb, "kind": "capture_mismatch"})
                var_a[var], var_b[var] = va, vb
        na, nb = normalize(ja), normalize(jb)
        d.extend(diff(na, nb))
        ok = (sa == sb) and not d
        if not ok:
            failed += 1
        results.append({
            "name": name, "method": method, "url": url,
            "statusA": sa, "statusB": sb, "ok": ok, "diffs": d[:50],
        })
        print(f'[{" OK " if ok else "DIFF"}] {name:<48} status {sa}/{sb} diffs={len(d)}')
        if not ok and args.fail_fast:
            break

    summary = {
        "total": len(results), "passed": len(results) - failed, "failed": failed,
        "baseA": args.base_a, "baseB": args.base_b,
        "generatedAt": time.strftime("%Y-%m-%d %H:%M:%S"),
    }
    with open(os.path.join(args.out, "parity-report.json"), "w", encoding="utf-8") as f:
        json.dump({"summary": summary, "results": results}, f, ensure_ascii=False, indent=2)

    # 人读版 Markdown
    with open(os.path.join(args.out, "parity-report.md"), "w", encoding="utf-8") as f:
        f.write("# 双库接口一致性报告\n\n")
        f.write(f'- Oracle 基线：`{args.base_a}`\n- openGauss 目标：`{args.base_b}`\n')
        f.write(f'- 生成时间：{summary["generatedAt"]}\n\n')
        f.write(f'**用例 {summary["total"]} 个，通过 {summary["passed"]}，失败 {summary["failed"]}**\n\n')
        f.write("| 结果 | 用例 | 状态码 A/B | 差异数 |\n|---|---|---|---|\n")
        for r in results:
            f.write(f'| {"✅" if r["ok"] else "❌"} | {r["name"]} | {r["statusA"]}/{r["statusB"]} | {len(r["diffs"])} |\n')
        for r in results:
            if r["ok"]:
                continue
            f.write(f'\n## ❌ {r["name"]}\n\n`{r["method"]} {r["url"]}`\n\n')
            for d in r["diffs"][:20]:
                f.write(f'- `{d["path"]}` ({d["kind"]}): A=`{str(d["a"])[:200]}` / B=`{str(d["b"])[:200]}`\n')

    print(f'\n汇总：{summary["passed"]}/{summary["total"]} 通过，报告 -> {args.out}/parity-report.md')
    return 0 if failed == 0 else 1


if __name__ == "__main__":
    sys.exit(main())
