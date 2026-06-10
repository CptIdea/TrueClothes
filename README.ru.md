# True Clothes

*[English version](README.md) · Гайд по датапакам: [CLOTHING_DATAPACK.ru.md](CLOTHING_DATAPACK.ru.md)*

Одежда, нарисованная **прямо на скине игрока**, в стандартной развёртке скина 64×64 — не
броня и не «висящий» слой. Базовая идея: берёшь скин, отрезаешь всё кроме (например) торса —
и получаешь футболку, совпадающую с этим скином.

## Статус — v1

- Слот одежды, хранится у каждого игрока в Data Attachment (`ItemStackHandler`).
- Отдельный экран, открывается по клавише (по умолчанию **N**).
- Рендер: миксин на `PlayerRenderer.getTextureLocation` возвращает скин с уже «впечённой»
  одеждой. Базовый скин читается **из GPU**, поэтому работает и для дефолтных, и для
  скачанных скинов без обращения к дисковому кэшу скинов.
- Экипировка синхронизируется на ближайших клиентов, так что другие видят твою одежду.

Цель: **Minecraft 1.21.1 / NeoForge (Mojmap, Java 21).**

## Сборка

Самодостаточная конфигурация ModDevGradle: NeoForge `21.1.233`, плагин
`net.neoforged.moddev 2.0.141`, Gradle 8.8, Java 21.

```
./gradlew runClient        # запустить dev-клиент
./gradlew build            # собрать jar
./gradlew copyToMods -PmodsDir=<путь>   # собрать и положить jar в папку модов
```

Конфиг миксинов объявлен в `neoforge.mods.toml` (`[[mixins]] config = "..."`). Современный
NeoForge в рантайме работает на официальных (Mojmap) именах, поэтому refmap не нужен.

## Маски — вырезание одежды из скина

В `tools/masks/` лежат готовые маски-помощники для развёртки скина 64×64 (перегенерировать —
`python tools/gen_masks.py`):

- `parts/<part>.png` — маска на каждую часть тела (голова, торс, правая рука, куртка, штаны…).
- `presets/<preset>.png` — объединения: `shirt`, `vest`, `pants`, `shorts`, `hat`, `full`.
- `regions_reference.png` (+ `_x8` увеличенная) — все зоны разными цветами.

Каждая маска — непрозрачно-белая на нужной зоне, прозрачная в остальном. Процесс в любом
редакторе:

> открыть скин → открыть маску части/пресета → выделить по альфе маски → инвертировать →
> удалить.

Останется текстура одежды (прозрачная везде, кроме самой вещи). Внутриигровой аналог —
`client.skin.ClothingMaskTool.cut(skin, regions)`, использующий те же прямоугольники
(`skin.SkinRegions`), так что вещь, вырезанная кодом, совпадает с вырезанной вручную.

## Создание одежды

Вся одежда — data-driven (определяется JSON + PNG в датапаке, без пересборки мода). Подробная
инструкция: **[CLOTHING_DATAPACK.ru.md](CLOTHING_DATAPACK.ru.md)**.

## Известные ограничения / дальнейшие шаги

- **Slim-модель.** Для скинов Alex (руки 3px) рисуй отдельный `female`-вариант текстуры,
  иначе рукава смещаются на 1px.
- **Полупрозрачность.** Флаг `translucent` в определении включает альфа-блендинг вместо
  замены пикселя (очки, вуали, тонировка).
- **Кэш текстур.** Скомпонованные текстуры освобождаются при выходе игрока из видимости и при
  перезагрузке ресурсов.

## Чек-лист версионно-зависимых API (1.21.1)

Если что-то не резолвится при сборке, типичные подозреваемые:
- `NativeImage#getPixelRGBA` / `setPixelRGBA` и `downloadTexture(int, boolean)`.
- `RenderSystem.bindTexture(int)`.
- `PacketDistributor.sendToPlayersTrackingEntityAndSelf` / `sendToPlayer` / `sendToServer`.
- `AttachmentType.serializable(...)`.
- `ClientTickEvent.Post`, `RegisterMenuScreensEvent`, `RegisterKeyMappingsEvent`,
  `RegisterClientExtensionsEvent`.
- Цель миксина `getTextureLocation(Lnet/minecraft/client/player/AbstractClientPlayer;)...`.
