# 验收证据快照

以下文件是 2026-12-04 最后一次全量迁移 + 双库验收的原始报告，随代码入库，便于复核结论。

| 文件 | 来源 | 内容 |
|---|---|---|
| `verify-report.snapshot.json` | `scripts/run_migration.sh all` | 203 张表的行数与内容哈希，`match: true` 表示一致 |
| `parity-readonly.snapshot.md` | `scripts/run_parity.sh` 只读阶段 | 45/45 通过 |
| `parity-write.snapshot.md` | `scripts/run_parity.sh` 读写阶段 | 35/35 通过 |

重新生成：

```bash
STOP_APP_CMD="..." bash scripts/run_migration.sh all     # 产出 verify-report.json
OUT=/tmp/parity bash scripts/run_parity.sh               # 产出 parity-report.md
```

文件名带 `.snapshot.` 是为了避开 `.gitignore` 对运行产物的忽略规则。


## CI 实跑快照（2026-12-04）

| 文件 | 来源 | 内容 |
|---|---|---|
| `verify-report.ci.json` | GitHub Actions run `47256285228` | 203 表，全部 `match: true` |
| `parity-readonly.ci.md` | 同一 run 只读阶段 | 45/45 通过 |
| `parity-write.ci.md` | 同一 run 读写阶段 | 35/35 通过 |

运行链接：https://github.com/kai-cn/rvSystem-backend/actions/runs/47256285228
`.snapshot.` 是本地最后一次全量迁移的产物，`.ci.` 是 GitHub Actions 上的产物，两者结论一致。
