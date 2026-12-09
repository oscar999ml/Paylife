import sys, pathlib
path = pathlib.Path(r"E:\proyectosAndroid\pastelPay_life1\app\src\main\java\com\example\pastelpaylife1\MainActivity.kt")
path.write_text(sys.stdin.read(), encoding='utf-8')
print('ok')
