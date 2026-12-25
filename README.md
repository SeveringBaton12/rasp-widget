# пары. · виджет БРУ

[Скачать APK для Android 8+](https://github.com/SeveringBaton12/rasp-widget/releases/latest/download/pairs-widget.apk) · [Все выпуски](https://github.com/SeveringBaton12/rasp-widget/releases) · [Сайт расписания](https://severingbaton12.github.io/rasp/)

Виджет показывает текущую или ближайшую пару, время и аудиторию. Можно добавить несколько виджетов и выбрать отдельную группу и подгруппу для каждого. Нажатие открывает расписание в браузере.

## Установка

1. Скачайте `pairs-widget.apk` из GitHub Releases. Если прежде устанавливали тестовый `pairs-debug.apk`, удалите его. Подпись выпуска отличается.
2. Откройте APK на телефоне. Если Android запросит разрешение на установку из этого источника, его можно отключить после установки.
3. На рабочем столе удерживайте свободное место, откройте «Виджеты» и выберите «пары. · БРУ». Отдельной иконки в списке приложений нет.
4. Введите название группы, нажмите «Найти группу», выберите подгруппу и добавьте виджет.

Android запрашивает обновление раз в 30 минут. Интервал может увеличиться из-за экономии заряда. Без подключения виджет показывает сохранённое расписание с отметкой «офлайн». Расписание неофициальное. [Источник БРУ](https://rasp.bru.by/).

## Что можно проверить

- [Манифест](AndroidManifest.xml) запрашивает только доступ в интернет.
- [Выбор группы](src/Setup.java) загружает открытый каталог и расписание с GitHub Pages. Название группы присутствует в адресе запроса. Выбор подгруппы хранится на телефоне.
- [Отображение и кэш](src/Pairs.java) работают без сторонних библиотек и аналитики. При удалении виджета его локальные настройки и кэш удаляются. У [сайта](https://github.com/SeveringBaton12/rasp), который открывается по нажатию, своя статистика.
- [Сборка](build.sh) и [проверка в GitHub Actions](.github/workflows/check.yml) доступны для просмотра.

## Проверка APK

Файл `SHA256SUMS` в выпуске содержит SHA-256 конкретного APK. Для проверки подписи используйте Android SDK Build Tools.

```sh
sha256sum -c SHA256SUMS
"$ANDROID_HOME/build-tools/36.0.0/apksigner" verify --print-certs pairs-widget.apk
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
git checkout v1.0.0
curl -fLO https://github.com/SeveringBaton12/rasp-widget/releases/download/v1.0.0/pairs-widget.apk
curl -fLO https://github.com/SeveringBaton12/rasp-widget/releases/download/v1.0.0/SHA256SUMS
sha256sum -c SHA256SUMS
./build.sh
python3 verify.py
```

Сценарий проверяет обе подписи и сравнивает содержимое каждого файла внутри APK, в том числе `classes.dex`, ресурсы и манифест. Подписи v2/v3 находятся за пределами файлов ZIP. Для локальной сборки создаётся собственный отладочный ключ, поэтому SHA-256 всего отладочного APK отличается. Сверяйте отпечаток сертификата выпуска отдельно.
