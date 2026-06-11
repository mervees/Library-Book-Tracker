@echo off
if not exist out mkdir out
javac -d out src\library\*.java && java -cp out library.LibraryApp
