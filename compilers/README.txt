CodeArena Toolchain Folders
============================

Development mode:
CodeArena scans the repository-local compilers/, tools/, and runtime/ folders
(up to 4 directory levels deep) before falling back to system PATH. The binary
directory is added to the child process PATH so DLLs resolve correctly.

Installed (packaged) mode:
CodeArena stores each Windows user's data and optional portable tools under:

  %APPDATA%\CodeArena\tools

Place portable toolchains in a subfolder there, for example:

1. Python:
   %APPDATA%\CodeArena\tools\python\python.exe
   (Windows Python embeddable zip or portable Python distribution)

2. C++ (MinGW-w64 / LLVM):
   %APPDATA%\CodeArena\tools\cpp\bin\g++.exe   (or clang++.exe)

3. Java:
   Not required. The Windows installer bundles a Java 27 runtime that includes
   java.exe and javac.exe.

Java, Python, and C++ code execution is local only. No network access is used.
