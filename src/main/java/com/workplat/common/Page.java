package com.workplat.common;


import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * Page
 * @description 分页类
 * @author zhuxiao
 * @date 2020/9/17 14:32
 */
public class Page<T> {
	protected transient final Log log = LogFactory.getLog(getClass());
	// 分页显示
	private int sum,// 总数
			sumPages,// 总页数
			curPage=1,// 当前页码
			from, to,// 起止数
			fromPage, toPage;// 起止页码，以１开始计算
	private int per =  20;// 每页显示数
	private int max = 5;
	private List<Integer> page;// 页面输出
	private boolean firstPage, lastPage, prePage, nextPage;// 是否显示：首页，尾页，前页，下页
	private List<T> resultList = new ArrayList<T>();

	public Page(){}
	/**
	 *
	 * @param curPage 当前页码
	 * @param per	每页数量
	 * @param sum	总记录数
	 * @param list	结果集数据
	 */
	public Page(int curPage, int per, int sum, List<T> list){
		this.setCurPage(curPage);
		this.setPer(per);
		this.page(sum);
		this.setResultList(list);
	}

	/**
	 *
	 * @param curPage 当前页码
	 * @param per	每页数量
	 * @param sum	总记录数
	 * @param list	结果集数据
	 * @param max 翻页按钮最大数量
	 */
	public Page(int curPage, int per, int sum, List<T> list, int max){
		this.setCurPage(curPage);
		this.setPer(per);
		this.max = max;
		this.page(sum);
		this.setResultList(list);
	}
	/**
	 * 分页显示
	 */
	// TODO 当 sum 为 0 时，看看 log，及页面的显示，稍微有点不通逻辑。
	public void page(int sum) {
		this.sum = sum;
		if (sum % per != 0) {
			sumPages = sum / per + 1;
		} else {
			sumPages = sum / per;
		}

		// 即刚第一次显示，初始化
		if (curPage == 0) {
			curPage = 1;
		}
		from = (curPage - 1) * per + 1;
		to = curPage * per;
		if (to > sum) {
			to = sum;
		}
		if (sumPages <= max) {
			fromPage = 1;
			toPage = sumPages;
		} else {
			if (curPage <= max/2) {
				fromPage = 1;
				toPage = max;
			} else {
				fromPage = curPage - max/2;
				toPage = curPage + max/2-1;
				if (toPage > sumPages) {
					toPage = sumPages;
				}
			}
		}
		if (fromPage != toPage) {
			page = new ArrayList<Integer>();
			for (int i = fromPage; i <= toPage; i++) {
				page.add(new Integer(i));
			}
		}
		if (fromPage > 1) {
			firstPage = true;
		}
		if (toPage < sumPages) {
			lastPage = true;
		}
		if (curPage > 1) {
			prePage = true;
		}
		if (curPage < toPage) {
			nextPage = true;
		}
	}

	public int getSumPages() {
		return sumPages;
	}

	public boolean isFirstPage() {
		return firstPage;
	}

	public boolean isLastPage() {
		return lastPage;
	}

	public boolean isPrePage() {
		return prePage;
	}

	public boolean isNextPage() {
		return nextPage;
	}

	public int getCurPage() {
		return curPage;
	}

	public void setCurPage(int curPage) {
		this.curPage = curPage;
	}

	public int getFrom() {
		return from;
	}

	public int getTo() {
		return to;
	}

	public List<Integer> getPage() {
		return page;
	}

	public int getSum() {
		return sum;
	}

	public int getPer() {
		return per;
	}

	public void setPer(int per) {
		this.per = per;
	}

	public int getMax() {
		return max;
	}
	public void setMax(int max) {
		this.max = max;
	}
	public List<T> getResultList() {
		return resultList;
	}

	public void setResultList(List<T> resultList) {
		this.resultList = resultList;
	}
	public int getToPage() {
		return toPage;
	}

}
