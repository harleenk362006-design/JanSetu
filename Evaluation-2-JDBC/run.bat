@echo off
if not exist out mkdir out
javac -d out -sourcepath src src\com\jansetu\main\Main.java || exit /b 1
java -cp "out;lib\mysql-connector-j.jar" com.jansetu.main.Main
