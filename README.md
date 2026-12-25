# Голос лиса / Voice of the Fox

**Minecraft Java 1.20.1 · Fabric · версия 3.0.1**

Мод о лисе Рине, чей голос пещеры разбили на осколки. Ты принимаешь его облик, сражаешься с тенями и возвращаешь ему песню.

*A mod about Rin, a fox whose voice was shattered by the caves. Take his form, fight the shadows and give him his song back.*

**[Гайд на русском](#гайд-на-русском) · [English guide](#english-guide)**

---

## Гайд на русском

### Содержание
[Установка](#установка) · [Сюжет](#сюжет) · [Подготовка](#подготовка) · [Камертон](#камертон) · [Лунная руда и структуры](#лунная-руда-и-структуры) · [Ритуал](#ритуал) · [Лисий облик](#лисий-облик) · [Способности](#способности) · [Эхо и осколки](#эхо-и-осколки) · [Возвращение голоса](#возвращение-голоса) · [Король Эха](#король-эха) · [Предметы](#предметы) · [Враги](#враги) · [Если не работает](#если-не-работает)

### Установка
1. Установи **Fabric Loader** для Minecraft 1.20.1.
2. Положи в папку `mods` **Fabric API** и `.jar` этого мода.
3. Удали старые версии мода, иначе игра не запустится.

Играть лучше в **выживании** и на сложности **не ниже лёгкой**: в творческом и на мирной враги не появляются.

### Сюжет
Лис Рин пел в аметистовых пещерах. От его песен чудовища засыпали. Однажды ему ответило Пустое Эхо, у которого не было ничего своего, и попыталось забрать голос. Песня разбилась на осколки.

Когда-то Рин вывел тебя из пещеры своей песней, поэтому только ты слышишь его без голоса. Чтобы вернуть долг, нужны лисьи уши, ноги и живучесть.

Главы открываются в **дневнике лиса**. Он выдаётся при первом входе (запасной крафт: книга + сладкие ягоды). **ПКМ** по воздуху покажет историю и твою **текущую цель**.

### Подготовка
| Что | Зачем | Где взять |
|---|---|---|
| 3 слитка железа, 1 осколок аметиста | камертон | руда; аметистовые жеоды |
| 4 лунных камня + аметистовый блок | Лунный алтарь | лунная руда; 4 осколка аметиста 2×2 |
| 4 свечи | круг | нить над пчелиными сотами (есть в святилище) |
| Огниво | зажечь свечи | железо + кремень (есть в святилище) |
| Сладкие ягоды | ритуал | кусты в тайге (есть в святилище) |

### Камертон
Крафт (Ж: железо, А: осколок аметиста):
```
Ж . Ж
. Ж .
. А .
```
**ПКМ** с камертоном. Перезарядка 3 секунды, он не тратится.
- **Пустота:** `Пустота: 7 бл.` значит, что по взгляду за стеной примерно в 7 блоках есть воздух. Дальность 24 блока.
- **Руда:** ближайшая в радиусе 8 блоков (уголь, железо, медь, золото, редстоун, лазурит, алмазы, изумруды). К ней протянется дорожка частиц. Древние обломки и кварц не ищет.
- **Сюжет:** при первом звоне ниже Y=50 под потолком тебе ответит Рин.
- **Шум:** после ритуала каждый звон ниже Y=50 добавляет 15% шума.

### Лунная руда и структуры
**Лунная руда:** мерцает в камне и глубинном сланце, высоты от −48 до 48. Нужна **железная кирка** или лучше. Даёт лунный камень, удача увеличивает добычу. Камертон тоже её находит.

**Лунный алтарь:** 4 лунных камня крестом вокруг аметистового блока.
```
. М .
М А М
. М .
```
**Святилище лиса** (на поверхности: леса, тайга, равнины, луга, саванна): каменная площадка с брёвнами и фонарями, в центре готовый алтарь и незажжённые свечи, в сундуке лунные камни, ягоды, огниво и припасы.

**Эхо-руины** (под землёй): зал из плитняка с эхо-кристаллом, аметистом, лунной рудой и сундуком с ценностями.

Найти с читами: `/locate structure foxboy:fox_shrine` и `/locate structure foxboy:echo_ruins`. Руда и структуры появляются **только в новых чанках**: в старом мире отойди в неисследованные места или создай новый мир.

### Ритуал
**Шаг 1. Рин.** Прозвони камертоном пещеру ниже Y=50 под потолком. Появится призрак Рина и расскажет, что делать. Позови его камертоном ещё раз, если забыл.

**Шаг 2. Алтарь.** Добудь лунные камни и собери алтарь или найди святилище.

**Шаг 3. Свечи.** Вид сверху (А: алтарь, С: горящая свеча, точка: пустой блок):
```
. . С . .
. . . . .
С . А . С
. . . . .
. . С . .
```
**Шаг 4.** Дождись ночи, возьми **сладкие ягоды** и нажми **ПКМ по алтарю**. Появится Рин.

**Шаг 5. Заклинания.** Открой чат (**T**) и повторяй за Рином по очереди:
1. `Луна, услышь мой голос`
2. `Хвост и уши, лисий шаг`
3. `Я принимаю песню Рина`

Регистр, запятые и «ё» не важны. На каждое даётся минута, ошибаться можно. Круг распадётся, если отойти дальше 8 блоков, погасить свечи, сломать алтарь или умереть.

**Вернуться в человека:** ПКМ по алтарю **ведром молока**. Облик сохраняется после смерти, **R** скрывает и возвращает его.

### Лисий облик
**Постоянно:** сила III, защита III (урон меньше на 60%), скорость II, прыгучесть II, регенерация I, ночное зрение. Значки эффектов скрыты.

**Внешность:** облик полностью заменяет твой скин: рыжий лис в лавандовом худи с ушками, лапами и пышным хвостом.

**Рост:** по умолчанию 2.1 блока, стоя в проход высотой 2 блока не пройти (только присев). **Стрелка вниз** уменьшает рост до 1 блока, **стрелка вверх** увеличивает до 3 блоков, шаг 0.1. Вместе с ростом меняются хитбокс и высота глаз.

**Движение:**
- **отпусти и нажми пробел в воздухе:** второй прыжок;
- **держать пробел при падении:** парение вперёд по взгляду;
- оба приёма спасают от урона при падении.

**Очарование:** обычные мобы не выбирают тебя целью. Тени мода (Эхо, гончие, глушители, Король) на это не ведутся.

**Выкачивание сил:** пустая рука, **Shift + ПКМ** по мобу: 2 сердца урона ему, 2 сердца и немного сытости тебе. Раз в 3 секунды.

**Запреты:** броня сама уходит в инвентарь (элитры и тыкву носить можно). Мечи, луки, арбалеты и трезубцы не работают. Инструменты и эхо-клинок разрешены.

### Способности
Работают только в лисьем облике. Клавиши можно поменять в настройках управления.

| Клавиша | Название | Что делает | Перезарядка | Когда пригодится |
|---|---|---|---|---|
| **Z** | Умиление | в радиусе 12 блоков враги 8 с дерутся друг с другом | 14 с | окружили |
| **B** | Рывок | бросок по направлению взгляда | 2 с | убежать, перепрыгнуть пропасть |
| **N** | Лисий огонь | 6 сердец урона и поджог, до 20 блоков | 3 с | враг издалека |
| **H** | Нюх | враги в 40 блоках светятся 10 с | 10 с | разведка пещеры |
| **J** | Тень | невидимость 8 с, враги теряют цель | 20 с | передышка |
| **K** | Удар лапами | 5 сердец урона и отброс в радиусе 5 | 7 с | толпа вплотную |
| **V** | Лисий крик | отброс и подсветка в радиусе 10 | 7 с | только после возвращения голоса |

**Про умиление:** одиночный враг и криперы просто замирают. Эхо, гончие и глушители замирают на 3 секунды. На Короля, дракона, визера и вардена оно не действует.

### Эхо и осколки
Эхо появляется, когда заполнена **шкала шума**. Условия: ритуал пройден, выживание, Верхний мир, **ниже Y=50**, над головой нет неба.

| Действие | Шум |
|---|---|
| Сломать блок | +8% |
| Ударить | +6% |
| Бежать | +10% в секунду |
| Камертон | +15% |
| Стоять или идти | −4% в секунду |
| Красться (Shift) | −16% в секунду |

Шкала видна от 20%. После возвращения голоса шум копится вдвое медленнее.

**Бой:** у Эха 15 сердец. Оно появляется в 6–12 блоках и повторяет твои звуки. С каждого, убитого тобой, падает **1 осколок голоса**. Нужно 3 для сюжета и ещё 3 на клинок и колокольчик.

**Эхо-кристалл** (нотный блок в центре, 4 осколка аметиста крестом): **ПКМ** или сигнал редстоуна. Эхо и Король 8 секунд идут на звон, а шум у игроков в 16 блоках пропадает.

### Возвращение голоса
1. Соедини на верстаке **3 осколка голоса и аметистовый блок** в любом порядке.
2. Ночью встань рядом с алтарём с четырьмя горящими свечами, в лисьем облике.
3. **ПКМ** с «Голосом лиса». Присесть не нужно.

Откроется **лисий крик (V)**.

### Король Эха
**Зов глубин:** эхо-кристалл, 2 алмаза и аметистовый блок в любом порядке. Используй **ПКМ** после возвращения голоса, ниже Y=50, под потолком. Расчисти зал хотя бы 3 блока в высоту, лучше 10×10.

**Король:** 80 сердец, полоса здоровья сверху. Каждые 10 секунд кричит, затемняет экран, если ты ближе 12 блоков, и зовёт слугу, если слуг мало.

**Тактика:**
- возьми колокольчик, 16+ печенья и клинок;
- издалека бей огнём (N), вблизи клинком;
- слуг сбивай ударом лапами (K);
- при темноте уходи рывком (B);
- эхо-кристалл отвлекает Короля на 8 секунд.

**Награда:** Сердце Эха, 3–6 алмазов и эпилог в дневнике.

### Предметы
Все лежат во вкладке **«Голос лиса»**.

**Колокольчик** (Г: золотой слиток, О: осколок голоса, А: осколок аметиста). Только в облике: тебе и игрокам в 10 блоках регенерация II на 8 с и 4 жёлтых сердца на 30 с. Перезарядка 30 с.
```
. Г .
Г О Г
. А .
```
**Лисье печенье:** 2 пшеницы + сладкие ягоды = 4 штуки. Можно есть сытым, даёт регенерацию на 5 с.

**Эхо-клинок** (2 осколка над палкой): подсвечивает и замедляет врага, лису лечит по полсердца за удар.
```
О
О
П
```
**Лисий оберег** (Г: золото, А: аметист, С: Сердце Эха): пока в инвентаре, в облике даёт огнестойкость и дыхание под водой.
```
. Г .
А С А
. А .
```

### Враги
| Враг | Где | Здоровье | Особенность | Добыча |
|---|---|---|---|---|
| Эхо | пещеры, на шум | 15 сердец | повторяет звуки | осколок голоса |
| Гончая тени | ночь и тёмные пещеры | 7 сердец | быстрая, ходят парами | ягоды, нить |
| Глушитель | ночь и тёмные пещеры | 30 сердец | замедляет и затемняет | аметист, железо |
| Король Эха | по Зову | 80 сердец | темнота и слуги | Сердце Эха, алмазы |

Гончие и глушители появляются только после ритуала, не больше четырёх рядом. **Факелы** не дают им появиться на освещённом месте. Без лисьего облика тени в темноте не видно.

### Если не работает
| Проблема | Что проверить |
|---|---|
| Ритуал не начинается | Рин уже отвечал камертону; ночь; 4 горящие свечи в двух блоках от алтаря; ягоды в правой руке |
| Рин не реагирует на заклинание | дождись фразы «Повторяй»; пиши в обычный чат без команды |
| Нет руды и святилищ | они только в новых чанках |
| Эхо не приходит | выживание; не мирная сложность; ниже Y=50; нет неба над головой; ритуал пройден |
| «Голос молчит» | облик включён (R); ночь; алтарь рядом и все свечи горят |
| Зов не срабатывает | голос уже возвращён; ниже Y=50; есть свободное место |
| Способности не нажимаются | облик включён; клавиши не заняты другими модами |

---

## English guide

### Contents
[Installation](#installation) · [Story](#story) · [Preparation](#preparation) · [Tuning Fork](#tuning-fork) · [Moon ore and structures](#moon-ore-and-structures) · [Ritual](#ritual) · [Fox form](#fox-form) · [Abilities](#abilities) · [Echo and shards](#echo-and-shards) · [Restoring the voice](#restoring-the-voice) · [Echo King](#echo-king) · [Items](#items) · [Enemies](#enemies) · [Troubleshooting](#troubleshooting)

*In-game story messages are currently in Russian only.*

### Installation
1. Install **Fabric Loader** for Minecraft 1.20.1.
2. Put **Fabric API** and this mod's `.jar` into the `mods` folder.
3. Remove older versions of the mod, or the game will not start.

Play in **Survival** on **Easy or higher**: enemies do not appear in Creative or on Peaceful.

### Story
Rin, a fox, used to sing in amethyst caves, and his songs put monsters to sleep. One day the Hollow Echo, which had nothing of its own, answered him and tried to take his voice. The song broke into shards.

Rin once led you out of a cave with that song, so only you can still hear him. To repay him you need a fox's ears, legs and toughness.

Chapters unlock in the **Fox Journal**, given on first join (also crafted from a book + sweet berries). **Right-click** the air to see the story and your **current goal**.

### Preparation
| Item | Used for | Where to get it |
|---|---|---|
| 3 iron ingots, 1 amethyst shard | Tuning Fork | ore; amethyst geodes |
| 4 moonstones + amethyst block | Moon Altar | Moon Ore; 4 shards 2×2 |
| 4 candles | circle | string above honeycomb (found in the shrine) |
| Flint and steel | lighting candles | iron + flint (found in the shrine) |
| Sweet berries | ritual | taiga bushes (found in the shrine) |

### Tuning Fork
Recipe (I: iron, A: amethyst shard):
```
I . I
. I .
. A .
```
**Right-click** to use. 3 s cooldown, never breaks.
- **Hollow:** shows the distance to open air behind a wall where you look, up to 24 blocks.
- **Ore:** shows the nearest ore within 8 blocks (coal, iron, copper, gold, redstone, lapis, diamond, emerald) with a particle trail. No ancient debris or quartz.
- **Story:** the first ring below Y=50 under a roof gets an answer from Rin.
- **Noise:** after the ritual, each ring below Y=50 adds 15% noise.

### Moon ore and structures
**Moon Ore** glows in stone and deepslate between Y −48 and 48. Needs an **iron pickaxe** or better, drops Moonstone, works with Fortune. The Tuning Fork finds it.

**Moon Altar:** 4 moonstones in a plus shape around an amethyst block.

**Fox Shrine** (surface: forests, taiga, plains, meadows, savanna): a stone platform with a ready altar, unlit candles and a chest with moonstones, berries, flint and steel.

**Echo Ruins** (underground): a tiled hall with an Echo Crystal, Moon Ore and a loot chest.

With cheats: `/locate structure foxboy:fox_shrine`, `/locate structure foxboy:echo_ruins`. Ore and structures generate **only in new chunks**.

### Ritual
1. Ring the Tuning Fork below Y=50 under a roof. Rin appears and tells you what to do.
2. Craft the Moon Altar or find a shrine.
3. Place 4 lit candles two blocks from the altar, one on each side.
4. At night, **right-click the altar** with sweet berries.
5. Open chat (**T**) and repeat Rin's spells. They are in Russian and must be typed as shown:
   - `Луна, услышь мой голос`
   - `Хвост и уши, лисий шаг`
   - `Я принимаю песню Рина`

One minute per spell. Case and punctuation do not matter. The circle breaks if you go more than 8 blocks away, the candles go out, or you die.

**Turn back:** right-click the altar with a milk bucket. **R** hides and shows the form.

### Fox form
**Always on:** Strength III, Resistance III (60% less damage), Speed II, Jump Boost II, Regeneration I, night vision. Effect icons are hidden.

**Look:** the form fully replaces your skin: an orange fox in a lavender hoodie with ears, paws and a tail.

**Height:** 2.1 blocks by default, so you cannot walk upright through a 2-block gap. **Down arrow** shrinks you to as low as 1 block, **Up arrow** grows you up to 3 blocks. Hitbox and eye height change too.

**Movement:**
- **release and press Space in mid-air:** double jump;
- **hold Space while falling:** glide toward where you look;
- both protect from fall damage.

**Charm:** regular mobs do not target you. The mod's shadows are not fooled.

**Power drain:** empty hand, **Shift + right-click** a mob: 2 hearts of damage, 2 hearts healed and some food. Every 3 s.

**Restrictions:** armor goes back to your inventory (elytra and pumpkin are fine). Swords, bows, crossbows and tridents do not work. Tools and the Echo Blade do.

### Abilities
Only in fox form. Keys can be rebound in Controls.

| Key | Name | Effect | Cooldown | Use it when |
|---|---|---|---|---|
| **Z** | Cute charm | enemies within 12 blocks fight each other for 8 s | 14 s | surrounded |
| **B** | Dash | leap where you look | 2 s | escaping, crossing gaps |
| **N** | Fox fire | 6 hearts and fire, up to 20 blocks | 3 s | ranged enemy |
| **H** | Sniff | enemies within 40 blocks glow for 10 s | 10 s | scouting |
| **J** | Shadow | 8 s invisibility, enemies lose you | 20 s | catching your breath |
| **K** | Paw slam | 5 hearts and knockback, radius 5 | 7 s | crowded |
| **V** | Fox scream | knockback and glow, radius 10 | 7 s | after restoring the voice |

A lone enemy and creepers just freeze when charmed. Echoes, hounds and silencers freeze for 3 s. The King, dragon, wither and warden are immune.

### Echo and shards
The Echo appears when the **noise bar** is full. Requirements: ritual done, Survival, Overworld, **below Y=50**, no sky above.

| Action | Noise |
|---|---|
| Break a block | +8% |
| Attack | +6% |
| Sprint | +10% per second |
| Tuning Fork | +15% |
| Stand or walk | −4% per second |
| Sneak | −16% per second |

The bar shows from 20%. Noise builds half as fast after the voice returns.

**Fight:** the Echo has 15 hearts, appears 6–12 blocks away and repeats your sounds. Each one you kill drops **1 Voice Shard**. You need 3 for the story and 3 more for the blade and bell.

**Echo Crystal** (note block in the center, 4 amethyst shards in a plus shape): right-click or power with redstone. The Echo and the King walk to it for 8 s, and noise is cleared for players within 16 blocks.

### Restoring the voice
1. Craft **3 Voice Shards + an amethyst block**, any order.
2. At night, in fox form, stand next to the altar with four lit candles.
3. **Right-click** with the Fox Voice.

This unlocks the **Fox scream (V)**.

### Echo King
**Call of the Deep:** Echo Crystal, 2 diamonds and an amethyst block, any order. Right-click it after restoring the voice, below Y=50, under a roof. Clear a room at least 3 blocks high, ideally 10×10.

**The King:** 80 hearts with a boss bar. Every 10 s he screeches, darkens your screen if you are within 12 blocks, and calls a servant if he has few.

**Tactics:** bring the bell, 16+ cookies and the blade. Use Fox fire from afar, Paw slam against servants, Dash out of the darkness, and the Echo Crystal to distract him for 8 s.

**Reward:** Echo Heart, 3–6 diamonds and the journal epilogue.

### Items
All are in the **Voice of the Fox** creative tab.

**Fox Bell** (G: gold ingot, V: voice shard, A: amethyst shard). Fox only: you and players within 10 blocks get Regeneration II for 8 s and 4 absorption hearts for 30 s. 30 s cooldown.
```
. G .
G V G
. A .
```
**Fox Cookie:** 2 wheat + sweet berries = 4. Edible when full, gives 5 s of Regeneration.

**Echo Blade** (2 shards above a stick): makes enemies glow and slow, heals the fox half a heart per hit.
```
V
V
S
```
**Fox Amulet** (G: gold, A: amethyst, H: Echo Heart): in your inventory it gives the fox fire resistance and water breathing.
```
. G .
A H A
. A .
```

### Enemies
| Enemy | Where | Health | Trait | Drops |
|---|---|---|---|---|
| Echo | caves, drawn by noise | 15 hearts | mimics sounds | Voice Shard |
| Shade Hound | night and dark caves | 7 hearts | fast, in pairs | berries, string |
| Silencer | night and dark caves | 30 hearts | slows and darkens | amethyst, iron |
| Echo King | summoned | 80 hearts | darkness and servants | Echo Heart, diamonds |

Hounds and silencers appear only after the ritual, at most four nearby. **Torches** stop them spawning in lit spots. Without the fox form, shadows are invisible in the dark.

### Troubleshooting
| Problem | Check |
|---|---|
| Ritual does not start | Rin has answered your fork; night; 4 lit candles; berries in main hand |
| No ore or shrines | they appear only in new chunks |
| No Echo | Survival; not Peaceful; below Y=50; no sky above; ritual done |
| "The voice is silent" | form visible (R); night; altar nearby, all candles lit |
| The Call fails | voice restored; below Y=50; enough room |
| Abilities do nothing | form active; keys not taken by other mods |
