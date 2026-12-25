# пары. · Расписание БРУ для Android

[Скачать приложение](https://github.com/SeveringBaton12/rasp-widget/releases/download/v2.0.0/pairs-app.apk) · [Все выпуски](https://github.com/SeveringBaton12/rasp-widget/releases)

Откройте «пары.» из списка приложений. Внутри работает [сайт расписания](https://severingbaton12.github.io/rasp/) в Android WebView. Для первой загрузки нужен интернет и актуальный Android System WebView. Избранное и локальные данные приложения хранятся отдельно от браузера. Интерфейс обновляется вместе с сайтом.

Установите APK на Android 8 или новее. Выпуск 1.0.0 можно обновить без удаления. Виджет входит в приложение. Добавьте его через меню рабочего стола и выберите группу и подгруппу. Цвета виджета зависят от системной темы. Нажатие открывает группу внутри приложения. Интервал обновления около 30 минут.

[Главное окно](src/Main.java) показывает сайт, открывает внешние ссылки, передаёт расписание в меню «Поделиться» и сохраняет календарь через системный диалог. Действует статистика сайта. Проверка APK охватывает код оболочки и виджета. [Веб-интерфейс](https://github.com/SeveringBaton12/rasp) загружается отдельно.

## Что можно проверить

- [Манифест](AndroidManifest.xml) запрашивает только доступ в интернет.
- [Выбор группы](src/Setup.java) загружает открытый каталог и расписание с GitHub Pages. Название группы присутствует в адресе запроса. Выбор подгруппы хранится на телефоне.
- [Отображение и кэш](src/Pairs.java) работают без сторонних библиотек и аналитики. При удалении виджета его локальные настройки и кэш удаляются. У [сайта](https://github.com/SeveringBaton12/rasp), который открывается по нажатию, своя статистика.
- [Сборка](build.sh) и [проверка в GitHub Actions](.github/workflows/check.yml) доступны для просмотра.

## Проверка APK

Файл `SHA256SUMS` в выпуске содержит SHA-256 конкретного APK. Для проверки подписи используйте Android SDK Build Tools.

```sh
sha256sum -c SHA256SUMS
"$ANDROID_HOME/build-tools/36.0.0/apksigner" verify --print-certs pairs-app.apk
```

Отпечаток SHA-256 сертификата выпуска

```text
f8afc6e8f0f0b189a3db2da911420ba8b99a568cb8fcfa69c61fcd15cef78832
```

## Сравнение с исходным кодом

Понадобятся Linux, Bash, JDK 17, Python 3, Android SDK Platform 36 и Build Tools 36.0.0. Переменная `ANDROID_HOME` указывает на каталог SDK. Для проверки конкретного выпуска используйте соответствующий тег.

```sh
git clone https://github.com/SeveringBaton12/rasp-widget.git
cd rasp-widget
git checkout v2.0.0
curl -fLO https://github.com/SeveringBaton12/rasp-widget/releases/download/v2.0.0/pairs-app.apk
curl -fLO https://github.com/SeveringBaton12/rasp-widget/releases/download/v2.0.0/SHA256SUMS
sha256sum -c SHA256SUMS
./build.sh
python3 verify.py
```

Сценарий проверяет обе подписи и сравнивает содержимое каждого файла внутри APK, в том числе `classes.dex`, ресурсы и манифест. Подписи v2/v3 находятся за пределами файлов ZIP. Для локальной сборки создаётся собственный отладочный ключ, поэтому SHA-256 всего отладочного APK отличается. Сверяйте отпечаток сертификата выпуска отдельно.
