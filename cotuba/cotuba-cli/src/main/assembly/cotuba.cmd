@echo off
rem
rem Sobe o Cotuba no module-path. Rode de qualquer diretorio:
rem
rem   cotuba.cmd -d ..\meu-livro -f epub -o meu-livro.epub
rem
rem Para ativar um plugin, largue o jar dele (e os das dependencias dele) em plugins\.

setlocal
set "COTUBA_HOME=%~dp0"

java --module-path "%COTUBA_HOME%modules;%COTUBA_HOME%plugins" -classpath "%COTUBA_HOME%classpath\*" @"%COTUBA_HOME%cotuba.args" %*

endlocal
