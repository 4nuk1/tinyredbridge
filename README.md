# Tiny Signal Bridge (tinybridge)
Аддон для Tiny Redstone 1.21.1 / NeoForge. Крошечный блок: ПКМ -> выбор стороны выхода
(север / восток / юг / запад / вверх). Выбранная сторона красная, остальные серые.
Поведение: как редстоун-факел — по умолчанию выдаёт 15 на выбранную сторону, при сигнале на любую другую сторону гаснет.
Рецепт: 1 блок редстоуна + 1 повторитель -> 2 штуки (shapeless).

Сборка: push на GitHub, workflow `.github/workflows/build.yml` соберёт jar (artifact `tinybridge-jar`).
Весь код, зависящий от API Tiny Redstone, находится в `TinyApi.java` и `BridgeCell.java`.
