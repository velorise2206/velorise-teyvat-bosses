@echo off
setlocal
python "%~dp0render_boss_gifs.py" %*
exit /b %ERRORLEVEL%
