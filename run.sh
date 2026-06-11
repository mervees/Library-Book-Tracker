#!/usr/bin/env bash
mkdir -p out
javac -d out src/library/*.java && java -cp out library.LibraryApp
