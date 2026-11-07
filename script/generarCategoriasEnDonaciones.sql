INSERT INTO categoria (activo, es_perecedero, es_usable, nombre)
VALUES (true, false, true, 'Vestimenta'),
		(true, true, false, 'Alimentos'),
		(true, false, false, 'Muebles'),
		(true, false, true, 'Utiles');

INSERT INTO subcategoria (activo, id_categoria, unidad_de_conteo, nombre)
VALUES (true, 1, 'Unidades', 'Camperas de abrigo'),
		(true, 1, 'Unidades', 'Remeras'),
		(true, 1, 'Unidades', 'Pantalones'),
		(true, 1, 'Unidades', 'Ropa infantil'),
		(true, 2, 'Kilogramos', 'Fideos secos'),
		(true, 2, 'Kilogramos', 'Arroz'),
		(true, 2, 'Kilogramos', 'Legumbres secas'),
		(true, 2, 'Litros', 'Aceite vegetal'),
		(true, 2, 'Litros', 'Salsa de tomate'),
		(true, 3, 'Unidades', 'Sillas'),
		(true, 3, 'Unidades', 'Mesas'),
		(true, 3, 'Unidades', 'Bancos'),
		(true, 3, 'Unidades', 'Armarios'),
		(true, 4, 'Unidades', 'Lapices'),
		(true, 4, 'Unidades', 'Lapiceras'),
		(true, 4, 'Unidades', 'Sacapuntas'),
		(true, 4, 'Unidades', 'Gomas de borrar'),
		(true, 4, 'Unidades', 'Tizas'),
		(true, 4, 'Unidades', 'Marcadores'),
		(true, 4, 'Unidades', 'Tijeras'),
		(true, 4, 'Unidades', 'Pegamento');