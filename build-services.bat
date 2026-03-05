@echo off
echo Building all services...

echo Building Habit Service...
cd habit-service
call gradlew.bat clean build
if %ERRORLEVEL% NEQ 0 (
    echo Error building Habit Service
    exit /b %ERRORLEVEL%
)
cd ..

echo Building Tracking Service...
cd tracking-service
call gradlew.bat clean build
if %ERRORLEVEL% NEQ 0 (
    echo Error building Tracking Service
    exit /b %ERRORLEVEL%
)
cd ..

echo Building Review Service...
cd review-service
call gradlew.bat clean build
if %ERRORLEVEL% NEQ 0 (
    echo Error building Review Service
    exit /b %ERRORLEVEL%
)
cd ..

echo Building Gateway Service...
cd gateway
call gradlew.bat clean build
if %ERRORLEVEL% NEQ 0 (
    echo Error building Gateway Service
    exit /b %ERRORLEVEL%
)
cd ..

echo All services built successfully!