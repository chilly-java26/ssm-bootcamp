一、HTML 文档结构
知识点	对应代码
文档类型声明	<!DOCTYPE html>
根元素	<html lang="zh-CN">
头部区域	<head>
字符编码	<meta charset="UTF-8">
页面标题	<title>
主体区域	<body>

二、标题标签
标签	对应代码
一级标题	<h1>员工信息登记系统</h1>
二级标题	<h2>员工列表</h2> <h2>新增员工</h2>

三、table 表格
知识点	对应代码
表格	<table>
表格行	<tr>
表头单元格	<th>
普通单元格	<td>
边框	border="1"
内边距	cellpadding="8"
单元格间距	cellspacing="0"

四、form 表单
知识点	对应代码
表单容器	<form>

五、input 输入元素
知识点	属性	对应代码
文本框	type="text"	<input type="text">
name 属性	name="..."	标识字段名
提示文字	placeholder="..."	输入框灰色提示
单选按钮	type="radio"	<input type="radio">
互斥单选	name 相同	name="gender"
提交按钮	type="submit"	<input type="submit">
重置按钮	type="reset"	<input type="reset">

六、select 下拉选择
知识点	对应代码
下拉框	<select>
选项	<option>
选项值	value="..."
默认选项	<option value=""> 空值显示"请选择"

七、段落与换行
知识点	对应代码
段落	<p>
知识点汇总表
分类	学到的标签/属性
页面结构	<!DOCTYPE> html head meta title body
标题	h1 h2
表格	table tr th td border cellpadding cellspacing
表单	form
输入框	input type="text" name placeholder
单选按钮	input type="radio" name value
下拉框	select option value
按钮	input type="submit" input type="reset"
段落	p