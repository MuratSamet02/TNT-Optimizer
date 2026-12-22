# -*- coding: utf-8 -*-
import json, os
import os as _os
P = _os.path.abspath(_os.path.join(_os.path.dirname(__file__), '..'))
# sütun sırası: en, tr, de, es, ru
SERVER = {
 "reload.done": ("Settings reloaded.", "Ayarlar yeniden yüklendi.", "Einstellungen neu geladen.", "Ajustes recargados.", "Настройки перезагружены."),
 "stats.line": ("Fast engine: {0} | Grouped: {1} | Merged TNT: {2} | Deferred: {3} | Removed blocks: {4} | Scale: {5}%",
   "Hızlı motor: {0} | Gruplanan: {1} | Birleşen TNT: {2} | Ertelenen: {3} | Kaldırılan blok: {4} | Ölçek: %{5}",
   "Schnelle Engine: {0} | Gruppiert: {1} | Zusammengeführte TNT: {2} | Verschoben: {3} | Entfernte Blöcke: {4} | Skala: {5}%",
   "Motor rápido: {0} | Agrupadas: {1} | TNT fusionado: {2} | Aplazadas: {3} | Bloques eliminados: {4} | Escala: {5}%",
   "Быстрый движок: {0} | Сгруппировано: {1} | Объединено TNT: {2} | Отложено: {3} | Удалено блоков: {4} | Масштаб: {5}%"),
 "preset.usage": ("Usage: /tntopt preset <vanilla|balanced|performance|lowend>", "Kullanım: /tntopt preset <vanilla|balanced|performance|lowend>",
   "Verwendung: /tntopt preset <vanilla|balanced|performance|lowend>", "Uso: /tntopt preset <vanilla|balanced|performance|lowend>", "Использование: /tntopt preset <vanilla|balanced|performance|lowend>"),
 "preset.applied": ("Preset applied: {0}", "Ön ayar uygulandı: {0}", "Preset angewendet: {0}", "Preajuste aplicado: {0}", "Пресет применён: {0}"),
 "menu.players_only": ("The menu can only be opened by players.", "Menü sadece oyunculara açılır.", "Das Menü kann nur von Spielern geöffnet werden.", "El menú solo puede abrirlo un jugador.", "Меню могут открывать только игроки."),
 "bench.players_only": ("Bench is for players only (it uses your location).", "Bench sadece oyunculara açılır (konumunu kullanır).", "Benchmark ist nur für Spieler (nutzt deine Position).", "El benchmark es solo para jugadores (usa tu posición).", "Бенчмарк только для игроков (использует вашу позицию)."),
 "bench.console_usage": ("Console usage: tntopt bench <world> <x> <y> <z> [power] [runs]", "Konsol kullanımı: tntopt bench <dünya> <x> <y> <z> [güç] [tekrar]", "Konsole: tntopt bench <Welt> <x> <y> <z> [Stärke] [Wiederholungen]", "Uso en consola: tntopt bench <mundo> <x> <y> <z> [potencia] [repeticiones]", "В консоли: tntopt bench <мир> <x> <y> <z> [мощность] [повторы]"),
 "bench.no_world": ("Unknown world or invalid coordinates.", "Bilinmeyen dünya veya geçersiz koordinat.", "Unbekannte Welt oder ungültige Koordinaten.", "Mundo desconocido o coordenadas no válidas.", "Неизвестный мир или неверные координаты."),
 "worlds.usage": ("Usage: /tntopt worlds [mode <whitelist|blacklist> | add <world> | remove <world>]", "Kullanım: /tntopt worlds [mode <whitelist|blacklist> | add <dünya> | remove <dünya>]", "Verwendung: /tntopt worlds [mode <whitelist|blacklist> | add <Welt> | remove <Welt>]", "Uso: /tntopt worlds [mode <whitelist|blacklist> | add <mundo> | remove <mundo>]", "Использование: /tntopt worlds [mode <whitelist|blacklist> | add <мир> | remove <мир>]"),
 "worlds.info": ("World filter: {0} | worlds: {1}", "Dünya filtresi: {0} | dünyalar: {1}", "Weltfilter: {0} | Welten: {1}", "Filtro de mundos: {0} | mundos: {1}", "Фильтр миров: {0} | миры: {1}"),
 "worlds.mode_set": ("World filter mode set: {0}", "Dünya filtresi modu ayarlandı: {0}", "Weltfilter-Modus gesetzt: {0}", "Modo de filtro de mundos establecido: {0}", "Режим фильтра миров установлен: {0}"),
 "worlds.added": ("Added to the world list: {0}", "Dünya listesine eklendi: {0}", "Zur Weltenliste hinzugefügt: {0}", "Añadido a la lista de mundos: {0}", "Добавлено в список миров: {0}"),
 "worlds.removed": ("Removed from the world list: {0}", "Dünya listesinden çıkarıldı: {0}", "Aus der Weltenliste entfernt: {0}", "Eliminado de la lista de mundos: {0}", "Удалено из списка миров: {0}"),
 "update.available": ("A new TNT Optimizer version is available: {0} (installed: {1}) — {2}", "Yeni bir TNT Optimizer sürümü var: {0} (kurulu: {1}) — {2}", "Neue TNT-Optimizer-Version verfügbar: {0} (installiert: {1}) — {2}", "Hay una nueva versión de TNT Optimizer: {0} (instalada: {1}) — {2}", "Доступна новая версия TNT Optimizer: {0} (установлена: {1}) — {2}"),
 "debug.tick": ("[TNTOpt debug] tick: last {0} ms | max {1} ms | longest single explosion {2} ms",
   "[TNTOpt debug] tick: son {0} ms | en yüksek {1} ms | tek patlama en yüksek {2} ms",
   "[TNTOpt debug] Tick: zuletzt {0} ms | max. {1} ms | längste Einzelexplosion {2} ms",
   "[TNTOpt debug] tick: último {0} ms | máx. {1} ms | explosión individual más larga {2} ms",
   "[TNTOpt debug] тик: последний {0} мс | макс. {1} мс | самый долгий взрыв {2} мс"),
 "debug.queues": ("[TNTOpt debug] queues: block groups {0} | grouped {1} | deferred {2} | tracked TNT {3} | adaptation {4}% | TPS≈{5}",
   "[TNTOpt debug] kuyruk: blok grubu {0} | gruplanan {1} | ertelenen {2} | takipteki TNT {3} | uyum %{4} | TPS≈{5}",
   "[TNTOpt debug] Warteschlangen: Blockgruppen {0} | gruppiert {1} | verschoben {2} | verfolgte TNT {3} | Anpassung {4}% | TPS≈{5}",
   "[TNTOpt debug] colas: grupos de bloques {0} | agrupadas {1} | aplazadas {2} | TNT seguidos {3} | adaptación {4}% | TPS≈{5}",
   "[TNTOpt debug] очереди: групп блоков {0} | сгруппировано {1} | отложено {2} | отслеживаемых TNT {3} | адаптация {4}% | TPS≈{5}"),
 "debug.reset": ("Counters reset.", "Sayaçlar sıfırlandı.", "Zähler zurückgesetzt.", "Contadores reiniciados.", "Счётчики сброшены."),
 "lang.usage": ("Usage: /tntopt lang <auto|en|tr|de|es|ru>", "Kullanım: /tntopt lang <auto|en|tr|de|es|ru>", "Verwendung: /tntopt lang <auto|en|tr|de|es|ru>", "Uso: /tntopt lang <auto|en|tr|de|es|ru>", "Использование: /tntopt lang <auto|en|tr|de|es|ru>"),
 "lang.set": ("Language set: {0}", "Dil ayarlandı: {0}", "Sprache gesetzt: {0}", "Idioma establecido: {0}", "Язык установлен: {0}"),
 "lang.auto": ("Auto (player's client language)", "Otomatik (oyuncunun istemci dili)", "Automatisch (Client-Sprache des Spielers)", "Automático (idioma del cliente del jugador)", "Авто (язык клиента игрока)"),
 "bench.header": ("[TNTOpt bench] power {0}, at your position (read-only, world unchanged) — {1} runs",
   "[TNTOpt bench] güç {0}, konumun (okuma-yalnız, dünya değişmedi) — {1} tekrar",
   "[TNTOpt bench] Stärke {0}, an deiner Position (nur lesend, Welt unverändert) — {1} Durchläufe",
   "[TNTOpt bench] potencia {0}, en tu posición (solo lectura, mundo sin cambios) — {1} repeticiones",
   "[TNTOpt bench] мощность {0}, на вашей позиции (только чтение, мир не изменён) — {1} повторов"),
 "bench.name.vanilla": ("Vanilla-style", "Vanilla tarzı", "Vanilla-Stil", "Estilo vanilla", "Ванильный"),
 "bench.row": ("{0}  {1} µs | {2} reads | {3} blocks", "{0}  {1} µs | {2} okuma | {3} blok", "{0}  {1} µs | {2} Lesezugriffe | {3} Blöcke", "{0}  {1} µs | {2} lecturas | {3} bloques", "{0}  {1} мкс | {2} чтений | {3} блоков"),
 "bench.speed": ("Speed (time): RAY_CACHE ×{0}, WAVEFRONT ×{1}  |  Fewer reads: ×{2} / ×{3}",
   "Hız (süre): RAY_CACHE ×{0}, WAVEFRONT ×{1}  |  Okuma azalması: ×{2} / ×{3}",
   "Tempo (Zeit): RAY_CACHE ×{0}, WAVEFRONT ×{1}  |  Weniger Lesezugriffe: ×{2} / ×{3}",
   "Velocidad (tiempo): RAY_CACHE ×{0}, WAVEFRONT ×{1}  |  Menos lecturas: ×{2} / ×{3}",
   "Скорость (время): RAY_CACHE ×{0}, WAVEFRONT ×{1}  |  Меньше чтений: ×{2} / ×{3}"),
 "bench.crater": ("Crater (vanilla = 100%): RAY_CACHE {0}%, WAVEFRONT {1}%  (above power 24 WAVEFRONT falls back to rays)",
   "Krater (vanilla = %100): RAY_CACHE %{0}, WAVEFRONT %{1}  (güç > 24'te WAVEFRONT ışına döner)",
   "Krater (Vanilla = 100%): RAY_CACHE {0}%, WAVEFRONT {1}%  (ab Stärke 24 fällt WAVEFRONT auf Strahlen zurück)",
   "Cráter (vanilla = 100%): RAY_CACHE {0}%, WAVEFRONT {1}%  (con potencia > 24 WAVEFRONT vuelve a rayos)",
   "Кратер (ваниль = 100%): RAY_CACHE {0}%, WAVEFRONT {1}%  (при мощности > 24 WAVEFRONT переходит на лучи)"),
 "bench.tip": ("Tip: the first run may look slower because of JIT warm-up; run the command twice.",
   "İpucu: ilk çalıştırmada JIT yüzünden sonuçlar biraz kötü çıkabilir; komutu 2 kez çalıştır.",
   "Tipp: Der erste Lauf kann wegen JIT-Aufwärmung langsamer wirken; führe den Befehl zweimal aus.",
   "Consejo: la primera ejecución puede parecer más lenta por el calentamiento de JIT; ejecuta el comando dos veces.",
   "Совет: первый запуск может быть медленнее из-за прогрева JIT; выполните команду дважды."),
 "metrics.enabled": ("bStats enabled. To disable, set enabled: false in plugins/bStats/config.yml.", "bStats etkin. Kapatmak için plugins/bStats/config.yml dosyasında enabled: false yapın.",
   "bStats ist aktiv. Zum Deaktivieren enabled: false in plugins/bStats/config.yml setzen.", "bStats activado. Para desactivarlo, pon enabled: false en plugins/bStats/config.yml.", "bStats включён. Чтобы отключить, укажите enabled: false в plugins/bStats/config.yml."),
 "metrics.absent": ("This build does not include bStats; no statistics will be sent.", "Bu derleme bStats içermiyor; istatistik gönderilmeyecek.",
   "Dieser Build enthält kein bStats; es werden keine Statistiken gesendet.", "Esta compilación no incluye bStats; no se enviarán estadísticas.", "Эта сборка не содержит bStats; статистика не отправляется."),
 "metrics.failed": ("Could not start bStats: {0}", "bStats başlatılamadı: {0}", "bStats konnte nicht gestartet werden: {0}", "No se pudo iniciar bStats: {0}", "Не удалось запустить bStats: {0}"),
 "error.tick": ("tick error (please report)", "tick hatası (bildirin)", "Tick-Fehler (bitte melden)", "error de tick (por favor, repórtalo)", "ошибка тика (сообщите о ней)"),
 "folia.notice": ("Folia mode (experimental): grouping, merging, adaptation and the GUI are disabled.", "Folia modu (deneysel): gruplama, birleştirme, otomatik uyum ve GUI devre dışı.",
   "Folia-Modus (experimentell): Gruppierung, Zusammenführung, Anpassung und GUI sind deaktiviert.", "Modo Folia (experimental): agrupación, fusión, adaptación y GUI desactivados.", "Режим Folia (экспериментальный): группировка, объединение, адаптация и GUI отключены."),
 "folia.stats": ("Folia engine: {0} blasts | removed blocks: {1} | avg compute: {2} µs", "Folia motoru: {0} patlama | kaldırılan blok: {1} | ort. hesap: {2} µs",
   "Folia-Engine: {0} Explosionen | entfernte Blöcke: {1} | Ø Berechnung: {2} µs", "Motor Folia: {0} explosiones | bloques eliminados: {1} | cálculo medio: {2} µs", "Движок Folia: {0} взрывов | удалено блоков: {1} | среднее вычисление: {2} мкс"),
 # ---- GUI
 "gui.on": ("ON", "AÇIK", "AN", "ACTIVADO", "ВКЛ"),
 "gui.off": ("OFF", "KAPALI", "AUS", "DESACTIVADO", "ВЫКЛ"),
 "gui.click_toggle": ("Click: toggle", "Tıkla: aç / kapat", "Klick: umschalten", "Clic: activar/desactivar", "Клик: вкл/выкл"),
 "gui.unlimited": ("Unlimited", "Sınırsız", "Unbegrenzt", "Ilimitado", "Без ограничений"),
 "gui.per_tick": ("{0} / tick", "{0} / tick", "{0} / Tick", "{0} / tick", "{0} / тик"),
 "gui.enabled.name": ("Optimization", "Optimizasyon", "Optimierung", "Optimización", "Оптимизация"),
 "gui.enabled.l1": ("Turns the whole plugin on/off", "Tüm eklentiyi açar/kapatır", "Schaltet das ganze Plugin ein/aus", "Activa/desactiva todo el plugin", "Включает/выключает весь плагин"),
 "gui.engine.name": ("Fast engine", "Hızlı motor", "Schnelle Engine", "Motor rápido", "Быстрый движок"),
 "gui.engine.l1": ("When off, vanilla explosions run", "Kapalıyken vanilla patlama çalışır", "Wenn aus, laufen Vanilla-Explosionen", "Si está apagado, funcionan las explosiones vanilla", "Если выключено, работают ванильные взрывы"),
 "gui.engine.l2": ("No explosion is ever cancelled", "Hiçbir patlama iptal edilmez", "Keine Explosion wird abgebrochen", "Ninguna explosión se cancela", "Ни один взрыв не отменяется"),
 "gui.algo.name": ("Algorithm: {0}", "Algoritma: {0}", "Algorithmus: {0}", "Algoritmo: {0}", "Алгоритм: {0}"),
 "gui.algo.l1": ("AUTO: WAVEFRONT for small, RAY_CACHE for big", "AUTO: küçükte WAVEFRONT, büyükte RAY_CACHE", "AUTO: WAVEFRONT bei kleinen, RAY_CACHE bei großen", "AUTO: WAVEFRONT en pequeñas, RAY_CACHE en grandes", "AUTO: WAVEFRONT для малых, RAY_CACHE для больших"),
 "gui.algo.l2": ("WAVEFRONT: fastest (approximate crater)", "WAVEFRONT: en hızlı (krater yaklaşık)", "WAVEFRONT: am schnellsten (Krater ungefähr)", "WAVEFRONT: el más rápido (cráter aproximado)", "WAVEFRONT: самый быстрый (кратер приблизительный)"),
 "gui.algo.l3": ("RAY_CACHE: vanilla-identical crater", "RAY_CACHE: vanilla ile aynı krater", "RAY_CACHE: Krater identisch mit Vanilla", "RAY_CACHE: cráter idéntico al vanilla", "RAY_CACHE: кратер как в ванили"),
 "gui.algo.l4": ("Click: next", "Tıkla: sıradaki", "Klick: nächster", "Clic: siguiente", "Клик: следующий"),
 "gui.auto.name": ("AUTO limit: power ≤ {0}", "AUTO sınırı: güç ≤ {0}", "AUTO-Grenze: Stärke ≤ {0}", "Límite AUTO: potencia ≤ {0}", "Предел AUTO: мощность ≤ {0}"),
 "gui.auto.l1": ("WAVEFRONT is used up to this power", "Bu güce kadar WAVEFRONT kullanılır", "Bis zu dieser Stärke wird WAVEFRONT genutzt", "Se usa WAVEFRONT hasta esta potencia", "До этой мощности используется WAVEFRONT"),
 "gui.step_pm1": ("Left: +1  Right: -1", "Sol: +1  Sağ: -1", "Links: +1  Rechts: -1", "Izq.: +1  Der.: -1", "ЛКМ: +1  ПКМ: -1"),
 "gui.bpt.name": ("Block removal: {0} / tick", "Blok kaldırma: {0} / tick", "Blockentfernung: {0} / Tick", "Eliminación de bloques: {0} / tick", "Удаление блоков: {0} / тик"),
 "gui.bpt.l1": ("Huge blasts are spread over ticks at this rate", "Dev patlamalar bu hızla tick'lere yayılır", "Riesige Explosionen werden mit dieser Rate auf Ticks verteilt", "Las explosiones enormes se reparten en ticks a este ritmo", "Огромные взрывы распределяются по тикам с такой скоростью"),
 "gui.bpt.l2": ("Left: +5000  Right: -5000  Shift: x10", "Sol: +5000  Sağ: -5000  Shift: x10", "Links: +5000  Rechts: -5000  Shift: x10", "Izq.: +5000  Der.: -5000  Mayús: x10", "ЛКМ: +5000  ПКМ: -5000  Shift: x10"),
 "gui.drop.name": ("Drop rate: {0}%", "Drop oranı: %{0}", "Drop-Rate: {0}%", "Tasa de drops: {0}%", "Доля дропа: {0}%"),
 "gui.step_pm10": ("Left: +10  Right: -10", "Sol: +10  Sağ: -10", "Links: +10  Rechts: -10", "Izq.: +10  Der.: -10", "ЛКМ: +10  ПКМ: -10"),
 "gui.ept.name": ("Explosion budget: {0}", "Patlama bütçesi: {0}", "Explosionsbudget: {0}", "Presupuesto de explosiones: {0}", "Бюджет взрывов: {0}"),
 "gui.ept.l1": ("Extra explosions are deferred, not cancelled", "Fazlası iptal edilmez, sonraki tick'e ertelenir", "Überschüssige Explosionen werden verschoben, nicht abgebrochen", "Las explosiones sobrantes se aplazan, no se cancelan", "Лишние взрывы откладываются, а не отменяются"),
 "gui.ept.l2": ("Left: +10  Right: -10  Shift: x10", "Sol: +10  Sağ: -10  Shift: x10", "Links: +10  Rechts: -10  Shift: x10", "Izq.: +10  Der.: -10  Mayús: x10", "ЛКМ: +10  ПКМ: -10  Shift: x10"),
 "gui.effect.name": ("Sounds/particles: {0} / tick", "Ses/partikül: {0} / tick", "Sounds/Partikel: {0} / Tick", "Sonidos/partículas: {0} / tick", "Звуки/частицы: {0} / тик"),
 "gui.effect.l1": ("Protects client FPS", "İstemci FPS'ini korur", "Schützt die Client-FPS", "Protege los FPS del cliente", "Защищает FPS клиента"),
 "gui.fire.name": ("Fire", "Yangın", "Feuer", "Fuego", "Огонь"),
 "gui.fire.l1": ("Explosions cause fire", "Patlama yangın çıkarsın", "Explosionen verursachen Feuer", "Las explosiones provocan fuego", "Взрывы вызывают огонь"),
 "gui.damage.name": ("Damage and knockback", "Hasar ve itme", "Schaden und Rückstoß", "Daño y retroceso", "Урон и отбрасывание"),
 "gui.damage.l1": ("Damages and pushes entities", "Canlılara hasar + knockback", "Schadet und stößt Entities", "Daña y empuja a las entidades", "Наносит урон и отбрасывает сущностей"),
 "gui.mergedrop.name": ("Drop merging", "Drop birleştirme", "Drop-Zusammenführung", "Fusión de drops", "Объединение дропов"),
 "gui.mergedrop.l1": ("Drops in the same place become one stack", "Aynı yerdeki droplar tek yığın", "Drops am selben Ort werden ein Stapel", "Los drops del mismo lugar forman una pila", "Дропы в одном месте становятся одной стопкой"),
 "gui.tntonly.name": ("TNT only", "Sadece TNT", "Nur TNT", "Solo TNT", "Только TNT"),
 "gui.tntonly.l1": ("When off, all explosions are affected", "Kapalıysa tüm patlamalar etkilenir", "Wenn aus, sind alle Explosionen betroffen", "Si está apagado, afecta a todas las explosiones", "Если выключено, затрагиваются все взрывы"),
 "gui.adaptive.name": ("Automatic adaptation", "Otomatik uyum", "Automatische Anpassung", "Adaptación automática", "Автоадаптация"),
 "gui.adaptive.l1": ("Tightens grouping and budgets when TPS drops,", "TPS düşünce gruplama sertleşir,", "Verschärft Gruppierung und Budgets bei sinkenden TPS,", "Endurece la agrupación y los presupuestos si bajan los TPS,", "Ужесточает группировку и бюджеты при падении TPS,"),
 "gui.adaptive.l2": ("relaxes when the server recovers", "bütçeler küçülür; toparlanınca geri döner", "lockert sich bei Erholung", "se relaja al recuperarse el servidor", "ослабляет после восстановления сервера"),
 "gui.dense.name": ("Dense explosion grouping", "Yoğun patlama gruplama", "Gruppierung dichter Explosionen", "Agrupación de explosiones densas", "Группировка плотных взрывов"),
 "gui.dense.l1": ("Over the threshold, nearby blasts are", "Eşik aşılınca yakın patlamalar", "Über der Schwelle werden nahe Explosionen", "Por encima del umbral, las explosiones cercanas", "При превышении порога близкие взрывы"),
 "gui.dense.l2": ("computed together as one stacked blast", "tek yığın patlama olarak hesaplanır", "gemeinsam als gestapelte Explosion berechnet", "se calculan juntas como una explosión apilada", "считаются вместе как один стопочный взрыв"),
 "gui.dthresh.name": ("Grouping threshold: {0} blasts/tick", "Gruplama eşiği: {0} patlama/tick", "Gruppierungsschwelle: {0} Explosionen/Tick", "Umbral de agrupación: {0} explosiones/tick", "Порог группировки: {0} взрывов/тик"),
 "gui.dthresh.l1": ("Below it, the exact vanilla path runs", "Altında birebir vanilla yolu çalışır", "Darunter läuft der exakte Vanilla-Pfad", "Por debajo se usa el camino vanilla exacto", "Ниже порога работает точный ванильный путь"),
 "gui.dthresh.l2": ("Left: +2  Right: -2  Shift: x5", "Sol: +2  Sağ: -2  Shift: x5", "Links: +2  Rechts: -2  Shift: x5", "Izq.: +2  Der.: -2  Mayús: x5", "ЛКМ: +2  ПКМ: -2  Shift: x5"),
 "gui.cell.name": ("Group cell: {0} blocks", "Grup hücresi: {0} blok", "Gruppenzelle: {0} Blöcke", "Celda de grupo: {0} bloques", "Ячейка группы: {0} блоков"),
 "gui.cell.l1": ("Larger = stricter grouping", "Büyük = daha sert gruplama", "Größer = strengere Gruppierung", "Mayor = agrupación más estricta", "Больше = строже группировка"),
 "gui.cell.l2": ("Left: +0.5  Right: -0.5", "Sol: +0.5  Sağ: -0.5", "Links: +0.5  Rechts: -0.5", "Izq.: +0.5  Der.: -0.5", "ЛКМ: +0.5  ПКМ: -0.5"),
 "gui.mergetnt.name": ("TNT merging", "TNT birleştirme", "TNT-Zusammenführung", "Fusión de TNT", "Объединение TNT"),
 "gui.mergetnt.l1": ("TNT with the same position/velocity/fuse", "Konum/hız/fitili aynı TNT'ler", "TNT mit gleicher Position/Geschwindigkeit/Zündschnur", "El TNT con igual posición/velocidad/mecha", "TNT с одинаковой позицией/скоростью/запалом"),
 "gui.mergetnt.l2": ("becomes one entity (exact result)", "tek entity olur (birebir sonuç)", "wird eine Entity (exaktes Ergebnis)", "se convierte en una entidad (resultado exacto)", "становится одной сущностью (точный результат)"),
 "gui.mergemin.name": ("Merge scan starts at: {0} TNT", "Birleştirme başlangıcı: {0} TNT", "Zusammenführung ab: {0} TNT", "La fusión empieza en: {0} TNT", "Объединение с: {0} TNT"),
 "gui.mergemin.l1": ("Scanning begins at this many TNT", "Bu kadar TNT olunca tarama başlar", "Der Scan beginnt bei dieser TNT-Anzahl", "El escaneo empieza con esta cantidad de TNT", "Сканирование начинается при таком числе TNT"),
 "gui.mergemin.l2": ("Left: +8  Right: -8  Shift: x8", "Sol: +8  Sağ: -8  Shift: x8", "Links: +8  Rechts: -8  Shift: x8", "Izq.: +8  Der.: -8  Mayús: x8", "ЛКМ: +8  ПКМ: -8  Shift: x8"),
 "gui.lang.name": ("Language: {0}", "Dil: {0}", "Sprache: {0}", "Idioma: {0}", "Язык: {0}"),
 "gui.lang.l1": ("Click: next language", "Tıkla: sıradaki dil", "Klick: nächste Sprache", "Clic: siguiente idioma", "Клик: следующий язык"),
 "gui.stats.name": ("Statistics", "İstatistikler", "Statistiken", "Estadísticas", "Статистика"),
 "gui.stats.s1": ("Fast-engine blasts: {0}", "Hızlı motor patlaması: {0}", "Explosionen (schnelle Engine): {0}", "Explosiones del motor rápido: {0}", "Взрывов быстрым движком: {0}"),
 "gui.stats.s2": ("Grouped blasts: {0}", "Gruplanan patlama: {0}", "Gruppierte Explosionen: {0}", "Explosiones agrupadas: {0}", "Сгруппированных взрывов: {0}"),
 "gui.stats.s3": ("Merged TNT: {0} (tracked: {1})", "Birleştirilen TNT: {0} (takipte: {1})", "Zusammengeführte TNT: {0} (verfolgt: {1})", "TNT fusionado: {0} (seguidos: {1})", "Объединено TNT: {0} (отслеживается: {1})"),
 "gui.stats.s4": ("Deferred blasts: {0}", "Ertelenen patlama: {0}", "Verschobene Explosionen: {0}", "Explosiones aplazadas: {0}", "Отложенных взрывов: {0}"),
 "gui.stats.s5": ("Removed blocks: {0} (queue: {1})", "Kaldırılan blok: {0} (kuyruk: {1})", "Entfernte Blöcke: {0} (Warteschlange: {1})", "Bloques eliminados: {0} (cola: {1})", "Удалено блоков: {0} (очередь: {1})"),
 "gui.stats.s6": ("Adaptation scale: {0}%  |  TPS ≈ {1}", "Uyum ölçeği: %{0}  |  TPS ≈ {1}", "Anpassungsskala: {0}%  |  TPS ≈ {1}", "Escala de adaptación: {0}%  |  TPS ≈ {1}", "Масштаб адаптации: {0}%  |  TPS ≈ {1}"),
 "gui.stats.s7": ("Average compute: {0} µs", "Ortalama hesap: {0} µs", "Durchschnittliche Berechnung: {0} µs", "Cálculo medio: {0} µs", "Среднее вычисление: {0} мкс"),
 "gui.reset.name": ("Reset statistics", "İstatistikleri sıfırla", "Statistiken zurücksetzen", "Reiniciar estadísticas", "Сбросить статистику"),
 "gui.reset.l1": ("Click", "Tıkla", "Klick", "Clic", "Клик"),
}
for k, v in SERVER.items():
    assert len(v) == 5, k

def jstr(s):
    return json.dumps(s, ensure_ascii=False)

lines = []
for k, v in SERVER.items():
    lines.append("        p(%s,\n          %s);" % (jstr(k), ",\n          ".join(jstr(x) for x in v)))
java = '''package dev.tntoptimizer.core;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Sunucu tarafı (Paper/Folia) çok dilli mesajlar. Mod tarafı Minecraft'ın kendi dil dosyalarını kullanır.
 * Yeni dil eklemek için: {@link Lang} içine ekle ve her p(...) çağrısına bir sütun daha ekle (docs/TRANSLATING.md).
 * Çeviri yoksa İngilizce, o da yoksa anahtarın kendisi gösterilir.
 */
public final class I18n {

    public enum Lang {
        EN("en", "English"), TR("tr", "Türkçe"), DE("de", "Deutsch"), ES("es", "Español"), RU("ru", "Русский");

        public final String code;
        public final String nativeName;

        Lang(String code, String nativeName) {
            this.code = code;
            this.nativeName = nativeName;
        }

        /** @return eşleşen dil; yoksa def */
        public static Lang byCode(String code, Lang def) {
            if (code == null) return def;
            String c = code.trim().toLowerCase(Locale.ROOT);
            int cut = Math.max(c.indexOf('_'), c.indexOf('-'));
            if (cut > 0) c = c.substring(0, cut);
            for (Lang l : values()) if (l.code.equals(c)) return l;
            return def;
        }
    }

    private static final Map<String, String[]> M = new HashMap<>();

    /** Test için: eksik çeviri veya diller arası uyumsuz {n} yer tutucuları. Boş liste = sorun yok. */
    public static java.util.List<String> problems() {
        java.util.List<String> out = new java.util.ArrayList<>();
        for (Map.Entry<String, String[]> e : M.entrySet()) {
            String[] v = e.getValue();
            if (v.length != Lang.values().length) {
                out.add(e.getKey() + ": " + v.length + " sütun");
                continue;
            }
            java.util.Set<String> base = placeholders(v[0]);
            for (int i = 0; i < v.length; i++) {
                if (v[i] == null || v[i].isEmpty()) {
                    out.add(e.getKey() + ": boş çeviri (" + Lang.values()[i].code + ")");
                } else if (!placeholders(v[i]).equals(base)) {
                    out.add(e.getKey() + ": yer tutucu uyumsuz (" + Lang.values()[i].code + ")");
                }
            }
        }
        return out;
    }

    private static java.util.Set<String> placeholders(String s) {
        java.util.Set<String> r = new java.util.TreeSet<>();
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) != '{') continue;
            int j = i + 1;
            while (j < s.length() && Character.isDigit(s.charAt(j))) j++;
            if (j > i + 1 && j < s.length() && s.charAt(j) == '}') r.add(s.substring(i, j + 1));
        }
        return r;
    }


    private I18n() {}

    private static void p(String key, String... values) {
        M.put(key, values);
    }

    /** Ayar değeri "auto" ise verilen yerel ayara (oyuncu/sistem), değilse sabit dile göre çözer. */
    public static Lang resolve(String setting, Locale locale) {
        if (setting != null && !setting.equalsIgnoreCase("auto")) {
            Lang l = Lang.byCode(setting, null);
            if (l != null) return l;
        }
        return Lang.byCode(locale == null ? null : locale.getLanguage(), Lang.EN);
    }

    public static boolean isValidSetting(String s) {
        return s != null && (s.equalsIgnoreCase("auto") || Lang.byCode(s, null) != null);
    }

    public static String t(Lang lang, String key, Object... args) {
        String[] v = M.get(key);
        String s;
        if (v == null) {
            s = key;
        } else {
            s = lang.ordinal() < v.length && v[lang.ordinal()] != null && !v[lang.ordinal()].isEmpty()
                    ? v[lang.ordinal()] : v[0];
        }
        for (int i = 0; i < args.length; i++) s = s.replace("{" + i + "}", String.valueOf(args[i]));
        return s;
    }

    static {
''' + "\n".join(lines) + '''
    }
}
'''
open(P + '/common/src/main/java/dev/tntoptimizer/core/I18n.java', 'w', encoding='utf-8').write(java)

# ------------------ MOD: Minecraft dil dosyaları ------------------
MOD = {
 "tntoptimizer.screen.title": ("TNT Optimizer",)*5,
 "tntoptimizer.screen.heading": ("TNT Optimizer — Settings", "TNT Optimizer — Ayarlar", "TNT Optimizer — Einstellungen", "TNT Optimizer — Ajustes", "TNT Optimizer — Настройки"),
 "tntoptimizer.on": SERVER["gui.on"], "tntoptimizer.off": SERVER["gui.off"],
 "tntoptimizer.unlimited": SERVER["gui.unlimited"],
 "tntoptimizer.blocks": ("%s blocks", "%s blok", "%s Blöcke", "%s bloques", "%s блоков"),
 "tntoptimizer.opt.enabled": ("Optimization: %s", "Optimizasyon: %s", "Optimierung: %s", "Optimización: %s", "Оптимизация: %s"),
 "tntoptimizer.opt.scope": ("Scope: %s", "Kapsam: %s", "Umfang: %s", "Alcance: %s", "Область: %s"),
 "tntoptimizer.scope.tnt": ("TNT only", "Sadece TNT", "Nur TNT", "Solo TNT", "Только TNT"),
 "tntoptimizer.scope.all": ("All explosions", "Tüm patlamalar", "Alle Explosionen", "Todas las explosiones", "Все взрывы"),
 "tntoptimizer.opt.algorithm": ("Algorithm: %s", "Algoritma: %s", "Algorithmus: %s", "Algoritmo: %s", "Алгоритм: %s"),
 "tntoptimizer.opt.auto_limit": ("AUTO limit: power ≤ %s", "AUTO sınırı: güç ≤ %s", "AUTO-Grenze: Stärke ≤ %s", "Límite AUTO: potencia ≤ %s", "Предел AUTO: мощность ≤ %s"),
 "tntoptimizer.opt.resistance": ("Resistance factor: %s", "Direnç çarpanı: %s", "Widerstandsfaktor: %s", "Factor de resistencia: %s", "Коэффициент сопротивления: %s"),
 "tntoptimizer.opt.adaptive_rays": ("Adaptive rays: %s", "Adaptif ışın: %s", "Adaptive Strahlen: %s", "Rayos adaptativos: %s", "Адаптивные лучи: %s"),
 "tntoptimizer.opt.adaptive": ("Automatic adaptation: %s", "Otomatik uyum: %s", "Automatische Anpassung: %s", "Adaptación automática: %s", "Автоадаптация: %s"),
 "tntoptimizer.opt.merge": ("TNT merging: %s", "TNT birleştirme: %s", "TNT-Zusammenführung: %s", "Fusión de TNT: %s", "Объединение TNT: %s"),
 "tntoptimizer.opt.particles": ("Particle limit (FPS): %s", "Partikül sınırı (FPS): %s", "Partikelgrenze (FPS): %s", "Límite de partículas (FPS): %s", "Лимит частиц (FPS): %s"),
 "tntoptimizer.opt.particle_budget": ("Particle budget: %s / tick", "Partikül bütçesi: %s / tick", "Partikelbudget: %s / Tick", "Presupuesto de partículas: %s / tick", "Бюджет частиц: %s / тик"),
 "tntoptimizer.opt.particle_dist": ("Particle distance: %s", "Partikül mesafesi: %s", "Partikeldistanz: %s", "Distancia de partículas: %s", "Дистанция частиц: %s"),
 "tntoptimizer.opt.tnt_render": ("TNT render limit: %s", "TNT çizim sınırı: %s", "TNT-Render-Grenze: %s", "Límite de renderizado de TNT: %s", "Лимит отрисовки TNT: %s"),
 "tntoptimizer.opt.tnt_budget": ("TNT render budget: %s", "TNT çizim bütçesi: %s", "TNT-Render-Budget: %s", "Presupuesto de renderizado de TNT: %s", "Бюджет отрисовки TNT: %s"),
 "tntoptimizer.opt.tnt_dist": ("TNT render distance: %s blocks", "TNT çizim mesafesi: %s blok", "TNT-Renderdistanz: %s Blöcke", "Distancia de renderizado de TNT: %s bloques", "Дистанция отрисовки TNT: %s блоков"),
 "tntoptimizer.opt.preset": ("Preset: %s  (click: next)", "Ön ayar: %s  (tıkla: sıradaki)", "Preset: %s  (Klick: nächstes)", "Preajuste: %s  (clic: siguiente)", "Пресет: %s  (клик: следующий)"),
 "tntoptimizer.preset.0": ("Vanilla-exact", "Birebir vanilla", "Vanilla-exakt", "Exacto vanilla", "Точно как ваниль"),
 "tntoptimizer.preset.1": ("Balanced", "Dengeli", "Ausgewogen", "Equilibrado", "Сбалансированный"),
 "tntoptimizer.preset.2": ("Performance", "Performans", "Leistung", "Rendimiento", "Производительность"),
 "tntoptimizer.preset.3": ("Low-end PC", "Düşük sistem", "Schwacher PC", "PC modesto", "Слабый ПК"),
 "tntoptimizer.stats": ("Computed: %s explosions | avg. %s µs | adaptation %s%%", "Hesaplanan: %s patlama | ort. %s µs | uyum %%%s",
                        "Berechnet: %s Explosionen | Ø %s µs | Anpassung %s%%", "Calculadas: %s explosiones | media %s µs | adaptación %s%%", "Вычислено: %s взрывов | ср. %s мкс | адаптация %s%%"),
 "tntoptimizer.done": ("Done", "Bitti", "Fertig", "Hecho", "Готово"),
 "modmenu.summaryTranslation.tntoptimizer": ("Fast explosion math for huge TNT blasts", "Dev TNT patlamaları için hızlı patlama hesabı",
     "Schnelle Explosionsberechnung für riesige TNT-Explosionen", "Cálculo rápido de explosiones para grandes explosiones de TNT", "Быстрый расчёт взрывов для огромных взрывов TNT"),
 "modmenu.descriptionTranslation.tntoptimizer": (
     "Fast explosion calculation, identical-TNT merging, automatic adaptation and client FPS limits. No explosion is ever cancelled.",
     "Hızlı patlama hesabı, özdeş TNT birleştirme, otomatik uyum ve istemci FPS sınırları. Hiçbir patlama iptal edilmez.",
     "Schnelle Explosionsberechnung, Zusammenführung identischer TNT, automatische Anpassung und Client-FPS-Grenzen. Keine Explosion wird abgebrochen.",
     "Cálculo rápido de explosiones, fusión de TNT idéntico, adaptación automática y límites de FPS del cliente. Ninguna explosión se cancela.",
     "Быстрый расчёт взрывов, объединение одинаковых TNT, автоадаптация и ограничения FPS клиента. Ни один взрыв не отменяется."),
}
for k, v in MOD.items():
    assert len(v) == 5, k
codes = ["en_us", "tr_tr", "de_de", "es_es", "ru_ru"]
d = P + '/fabric/src/main/resources/assets/tntoptimizer/lang'
os.makedirs(d, exist_ok=True)
for i, c in enumerate(codes):
    data = {k: v[i] for k, v in MOD.items()}
    json.dump(data, open(d + '/%s.json' % c, 'w', encoding='utf-8'), ensure_ascii=False, indent=2)
    open(d + '/%s.json' % c, 'a', encoding='utf-8').write("\n")
print(len(SERVER), "sunucu anahtarı;", len(MOD), "mod anahtarı;", codes)
