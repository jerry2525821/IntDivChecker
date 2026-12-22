# Java 整数除法检查工具

用 Tai-e 检查类似 `double avg = sum / n;` 的写法。假如 sum 和 n 都是 int，算出来的平均数可能少了小数部分。

[项目报告](report.md)　[工具代码](Check.java)　[测试用例](Example.java)

## 怎么运行

用 JDK 17，把课程版的 `tai-e-all-0.5.5-SNAPSHOT.jar` 复制到这个目录，改名为 `tai-e.jar`。如果还没编译过 Tai-e，可以在[课程仓库](https://github.com/Flying2019/sa-lab-handout/tree/08bdd31ed1aaeea0cc0d2840eaf1a2d2cbc2fd47/handout/Tai-e)的 `handout/Tai-e` 目录运行 `.\gradlew.bat fatJar`，生成的 jar 在 build 目录里。

在 Check.java 所在的目录运行下面两条命令。

```sh
javac -encoding UTF-8 -g -d classes Example.java
java "-Dfile.encoding=UTF-8" -cp tai-e.jar Check.java classes Example
```

第一条编译测试用例，第二条运行检查工具。结果在 Tai-e 的日志后面，Example 一共会有 7 条提示。这里使用类名指定检查对象，所以看到没有指定 main class 的提示也可以继续看后面的结果。

检查自己的程序时，把第一条命令中的 Example.java 换成自己的文件名，把第二条命令最后的 Example 换成对应的类名。有包名的话要写全，比如 `demo.Test`。一次检查一个类。
