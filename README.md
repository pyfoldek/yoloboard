<p align="center"><img src="docs/icon.svg" width="120" alt="YoloBoard"></p>

<h1 align="center">YoloBoard</h1>

<p align="center">Клавиатура без интернета:<br>исправляет раскладку и шифрует сообщения</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-8%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android: 8+">
  <a href="https://github.com/HeliBorg/HeliBoard"><img src="https://img.shields.io/badge/%D0%BE%D1%81%D0%BD%D0%BE%D0%B2%D0%B0-HeliBoard-6750A4?style=for-the-badge" alt="основа: HeliBoard"></a>
  <img src="https://img.shields.io/badge/%D0%BB%D0%B8%D1%86%D0%B5%D0%BD%D0%B7%D0%B8%D1%8F-GPL--3.0-4F378B?style=for-the-badge" alt="лицензия: GPL-3.0">
</p>

<p align="center"><a href="https://yolo.pyfold.org"><b>Скачать APK</b></a></p>

<p align="center">
  <img src="docs/screens/dark.webp" width="32%" alt="Тёмная">
  <img src="docs/screens/light.webp" width="32%" alt="Светлая">
  <img src="docs/screens/green.webp" width="32%" alt="Зелёная">
</p>

## Приватность

- Нет разрешения на интернет. Сборка падает, если оно появится в APK
- Инкогнито для выбранных приложений: слова и буфер там не запоминаются
- Клавиатуры не видно на скриншотах и записи экрана при вводе пароля или всегда
- Скопированные пароли не попадают в историю буфера
- Всё запомненное стирается одной кнопкой
- Сбор данных о жестах из HeliBoard отключён

## Инструменты

- Исправление раскладки: `ghbdtn` → `привет`, долгое нажатие исправляет весь текст
- Секретные сообщения: текст шифруется фразой (AES-256-GCM) и читается только на клавиатуре собеседника
- Калькулятор: `12*3=` и ответ над клавишами
- Генератор паролей
- Чистка ссылок от меток слежки

## Оформление

Палитра обоев, девять готовых или свой оттенок, чистый чёрный, скругление от прямых углов до пилюль, анимация нажатия.

## Сборка

`./gradlew :app:assembleRelease`, нужны JDK 21 и NDK 28.0.13004108. Без NDK проверить код можно так: `./gradlew :app:testDebugUnitTest -PskipNative`, снимки экранов появятся в `app/build/screens`.

## Лицензия

GPL-3.0, как и у HeliBoard. Части из AOSP под Apache-2.0. Спасибо HeliBorg и всем участникам HeliBoard, OpenBoard и AOSP.
