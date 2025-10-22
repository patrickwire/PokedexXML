#!/bin/bash

# Script to check Android logs for MainActivity

echo "Checking for connected devices..."
adb devices

echo ""
echo "Clearing old logs..."
adb logcat -c

echo ""
echo "Starting log capture for MainActivity..."
echo "Press Ctrl+C to stop"
echo ""

# Filter logs for MainActivity
adb logcat -s MainActivity:D MainActivity:E
