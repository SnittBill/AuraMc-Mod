# AuraMc-Mod

Клиентский мод сети **AuraMC** (`play.aura-game.pro`) для Fabric и Forge.

## Что делает

- рисует меню, карту планет, миникарту и худы у игрока, без задержек от сервера;
- сам скачивает и включает ресурспак сервера, 3D или 2D на выбор;
- показывает гардероб на персонаже без отставания;
- назначает способности и джетпак на любые клавиши: команда `/mod`;
- позволяет двигать и менять размер миникарты и панели уровня;
- пускает на сервер по любому адресу: `play.aura-game.pro`, `eu.aura-game.pro`, `ru.aura-game.pro` или по введённому IP;
- сообщает в главном меню о новой версии и обновляется одной кнопкой.

## Какой файл скачать

| Minecraft | Fabric | Forge |
| --- | --- | --- |
| 26.2 | `auramc-mod-fabric-26.2.jar` | `auramc-mod-forge-26.2.jar` |
| 26.1 – 26.1.2 | `auramc-mod-fabric-26.1.2.jar` | `auramc-mod-forge-26.1.2.jar` |
| 1.21.11 | `auramc-mod-fabric-1.21.11.jar` | `auramc-mod-forge-1.21.11.jar` |
| 1.21.9 – 1.21.10 | `auramc-mod-fabric-1.21.10.jar` | `auramc-mod-forge-1.21.10.jar` |
| 1.21.6 – 1.21.8 | `auramc-mod-fabric-1.21.8.jar` | `auramc-mod-forge-1.21.8.jar` |
| 1.21.5 | `auramc-mod-fabric-1.21.5.jar` | `auramc-mod-forge-1.21.5.jar` |
| 1.21.4 | `auramc-mod-fabric-1.21.4.jar` | `auramc-mod-forge-1.21.4.jar` |
| 1.21.2 – 1.21.3 | `auramc-mod-fabric-1.21.3.jar` | `auramc-mod-forge-1.21.3.jar` |
| 1.21 – 1.21.1 | `auramc-mod-fabric-1.21.1.jar` | `auramc-mod-forge-1.21.1.jar` |

## Установка

1. Поставь [Fabric Loader](https://fabricmc.net/use/installer/) или [Forge](https://files.minecraftforge.net/) для своей версии игры.
2. Скачай файл из таблицы со страницы [Releases](https://github.com/SnittBill/AuraMc-Mod/releases/latest).
3. Положи его в папку `.minecraft/mods` и запусти игру.

Fabric API не нужен.

## Сборка

Нужна Java 25.

```
./gradlew build
```

Готовые файлы лежат в `versions/<версия>/build/libs`.

## Устройство

| Папка | Что внутри |
| --- | --- |
| `common` | Протокол, меню, карта, худы, паки и обновление. От Minecraft не зависит. |
| `client/src/main` | Экраны, ввод, паки и отрисовка, общие для всех версий игры. |
| `client/src/<от>-<до>` | Код, общий для этого диапазона версий игры. |
| `versions/<версия>` | Код и настройки только одной версии. |
| `fabric`, `forge` | Точки входа и описания мода для загрузчиков. |

Автор: **AuraMC - Framan**
