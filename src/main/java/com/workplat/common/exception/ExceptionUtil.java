package com.workplat.common.exception;

public class ExceptionUtil {
	
	private enum Target{
		TARGET_CONSOLE,
		TARGET_HTML
	}

	private static String exceptionToString(Exception exception,Target target) {
		String enterString = "\n";
		switch (target) {
		case TARGET_CONSOLE:
			break;
		case TARGET_HTML:
			enterString = "<br>";
			break;
		default:
			break;
		}
		StringBuffer exceptionString = new StringBuffer();
		exceptionString.append(exception+":");
		StackTraceElement[] messages = exception.getStackTrace();
		for (int i = 0; i < messages.length; i++) {
			exceptionString.append(enterString);
			exceptionString.append("at ");
			exceptionString.append(messages[i].getClassName());
			exceptionString.append("."+messages[i].getMethodName());
			exceptionString.append("(");
			String fileName = messages[i].getFileName();
			if(fileName==null) {
				fileName = "Unknown Source";
			}
			exceptionString.append(fileName);
			int lineNumber = messages[i].getLineNumber();
			if(lineNumber>-1) {
				exceptionString.append(":"+lineNumber);
			}
			exceptionString.append(")");
		}
		return exceptionString.toString();
	}
	
	public static String exceptionToHtmlString(Exception exception) {
		return exceptionToString(exception, Target.TARGET_HTML);
	}
	
	public static String exceptionToConsoleString(Exception exception) {
		return exceptionToString(exception, Target.TARGET_CONSOLE);
	}
}
