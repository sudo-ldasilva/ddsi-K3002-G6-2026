INSERT INTO mision (cantidad_necesaria, tipo_mision, nombre, unidad_de_medida)
VALUES (2, 'Racha', 'Donar 2 meses consecutivos', 'Meses'),
		(6, 'Racha', 'Donar 6 meses consecutivos', 'Meses'),
		(3, 'Completitud', 'Donar 3 categorias distintas', 'Categorias'),
		(7, 'Completitud', 'Donar 7 categorias distintas', 'Categorias'),
		(5, 'HabilDonador', 'Donar 5 bienes en una donacion', 'Bienes'),
		(15, 'HabilDonador', 'Donar 15 bienes en una donacion', 'Bienes'),
		(10, 'DonacionExitosa', 'Realizar 10 donaciones exitosas', 'Donaciones'),
		(20, 'DonacionExitosa', 'Realizar 20 donaciones exitosas', 'Donaciones');

INSERT INTO categoria (categoria_siguiente_id, nombre)
VALUES (null, 'Colaborador'),
		(null, 'Sostenedor'),
		(null, 'Transformador');

UPDATE categoria
SET categoria_siguiente_id = id + 1
WHERE id <= 2;

INSERT INTO categoria_misiones (categoria_id, misionesacompletar_id)
VALUES (1, 1),
		(1, 3),
		(1, 5),
		(1, 7),
		(2, 2),
		(2, 4),
		(2, 6),
		(2, 8);
