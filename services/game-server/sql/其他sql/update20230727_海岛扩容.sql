create table decorate_building_backup like decorate_building;
INSERT INTO decorate_building_backup SELECT * FROM decorate_building;
update decorate_building set x=x+12;