-- Frei erfundene Filme und Verfügbarkeiten für die lokale Entwicklung.
INSERT INTO movies (id, title, release_year, genre, description, data_as_of) VALUES
('blaue-stunde', 'Blaue Stunde', 2022, 'Drama', 'Als die letzte U-Bahn ausfällt, streifen eine Fotografin und ein Nachtbusfahrer bis zum Morgen durch die Stadt.', DATE '2026-11-24'),
('die-letzte-welle', 'Die letzte Welle', 2024, 'Drama', 'Vor dem Verkauf ihres Elternhauses kehrt Mara auf eine kleine Insel zurück. Die Tonbänder ihres Vaters führen sie noch einmal hinaus aufs Meer.', DATE '2026-11-24'),
('hinter-den-duenen', 'Hinter den Dünen', 2023, 'Roadmovie', 'Zwei Schwestern fahren mit einem alten Lieferwagen durch die Wüste. Ihr einziger Wegweiser ist eine Postkarte ohne Absender.', DATE '2026-11-24'),
('lichtjahre', 'Lichtjahre', 2025, 'Science-Fiction', 'Eine Funktechnikerin empfängt am Rand des Sonnensystems eine Nachricht in ihrer eigenen Stimme. Die Antwort würde Jahre brauchen.', DATE '2026-11-24'),
('nordgrat', 'Nordgrat', 2021, 'Abenteuer', 'Kurz vor dem ersten Schnee bricht eine Bergführerin zum verlassenen Observatorium am Nordgrat auf. Dort brennt seit Tagen Licht.', DATE '2026-11-24'),
('zwischen-den-baeumen', 'Zwischen den Bäumen', 2024, 'Mystery', 'Ein Kartograf vermisst ein Waldstück, durch das bald eine Straße führen soll. Jeden Morgen liegt der markierte Pfad an einer anderen Stelle.', DATE '2026-11-24');

INSERT INTO movie_offers (movie_id, country, provider, kind) VALUES
('blaue-stunde', 'DE', 'Netflix', 'Abo'),
('blaue-stunde', 'DE', 'Apple TV', 'Leihe'),
('blaue-stunde', 'AT', 'Prime Video', 'Abo'),
('blaue-stunde', 'US', 'Apple TV', 'Kauf'),
('die-letzte-welle', 'DE', 'Prime Video', 'Abo'),
('die-letzte-welle', 'AT', 'Apple TV', 'Leihe'),
('die-letzte-welle', 'US', 'Prime Video', 'Leihe'),
('hinter-den-duenen', 'DE', 'Apple TV', 'Kauf'),
('hinter-den-duenen', 'US', 'Prime Video', 'Abo'),
('lichtjahre', 'DE', 'Disney+', 'Abo'),
('lichtjahre', 'DE', 'Apple TV', 'Kauf'),
('lichtjahre', 'AT', 'Disney+', 'Abo'),
('lichtjahre', 'US', 'Disney+', 'Abo'),
('nordgrat', 'DE', 'Prime Video', 'Leihe'),
('nordgrat', 'AT', 'Netflix', 'Abo'),
('nordgrat', 'US', 'Apple TV', 'Leihe'),
('zwischen-den-baeumen', 'DE', 'Netflix', 'Abo'),
('zwischen-den-baeumen', 'AT', 'Apple TV', 'Kauf');
