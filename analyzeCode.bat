@echo off
 title AnalyzeCode script
 REM NOTE: AnalyzeCode.jar must exist in your %userprofile%\git directory
 java -jar %userprofile%\git\AnalyzeCode.jar %*
