CREATE PROCEDURE `deduct_resources`(
    IN p_id BIGINT,
    IN p_flame INT
)
deduct_resources:
BEGIN
    DECLARE flame_need DECIMAL(20,2);
    DECLARE mojo_need DECIMAL(20,2);
    DECLARE rareEarth2_need DECIMAL(20,2);
    DECLARE rareEarth_need DECIMAL(20,2);
    DECLARE iron2_need DECIMAL(20,2);
    DECLARE iron_need DECIMAL(20,2);
    DECLARE oil2_need DECIMAL(20,2);
    DECLARE oil_need DECIMAL(20,2);
    DECLARE food2_need DECIMAL(20,2);
    DECLARE food_need DECIMAL(20,2);
    DECLARE flame_left DECIMAL(20, 2);

    -- 检查传入参数是否合法
    IF p_id IS NULL OR p_flame IS NULL OR p_id = 0 THEN
        SELECT 'Parameter is invalid or null';
        LEAVE deduct_resources;
    END IF;

    SET flame_left = p_flame;

    -- 获取用户资源表信息
    SELECT
        food, oil, iron, rareEarth,
        food2, oil2, iron2, rareEarth2,
        mojo, flame
    INTO
        @food, @oil, @iron, @rareEarth,
        @food2, @oil2, @iron2, @rareEarth2,
        @mojo, @flame
    FROM user_info WHERE id = p_id;

    SET flame_need = flame_left;
    SET mojo_need = 0;
    SET rareEarth2_need = 0;
    SET rareEarth_need = 0;
    SET iron2_need = 0;
    SET iron_need = 0;
    SET oil2_need = 0;
    SET oil_need = 0;
    SET food2_need = 0;
    SET food_need = 0;

    IF flame_need > @flame THEN -- 代币不够扣除
        SET flame_need = @flame;
        SET flame_left = flame_left - flame_need; -- 剩余需要扣除代币数量
        SET mojo_need = FLOOR(flame_left * 20); -- 转换为需要扣除的黄金
        IF mojo_need > @mojo THEN
            SET mojo_need = @mojo;
            SET flame_left = flame_left - FLOOR(mojo_need / 20);
            SET rareEarth2_need = FLOOR(flame_left * 833.33);
            IF rareEarth2_need > @rareEarth2 THEN
                SET rareEarth_need = rareEarth2_need - @rareEarth2;
                SET rareEarth2_need = @rareEarth2;
                IF rareEarth_need > @rareEarth THEN
                    SET rareEarth_need = @rareEarth;
                    SET flame_left = flame_left - FLOOR((rareEarth2_need + rareEarth_need) / 833.33);
                    SET iron2_need = FLOOR(flame_left * 1666.67);
                    IF iron2_need > @iron2 THEN
                        SET iron_need = iron2_need - @iron2;
                        SET iron2_need = @iron2;
                        IF iron_need > @iron THEN
                            SET iron_need = @iron;
                            SET flame_left = flame_left - FLOOR((iron2_need + iron_need) / 1666.67);
                            SET oil2_need = FLOOR(flame_left * 10000);
                            IF oil2_need > @oil2 THEN
                                SET oil_need = oil2_need - @oil2;
                                SET oil2_need = @oil2;
                                IF oil_need > @oil THEN
                                    SET oil_need = @oil;
                                    SET flame_left = flame_left - FLOOR((oil2_need + oil_need) / 10000);
                                    SET food2_need = FLOOR(flame_left * 10000);
                                    IF food2_need > @food2 THEN
                                        SET food_need = LEAST(food2_need - @food2, @food);
                                        SET food2_need = @food2;
                                    END IF;
                                END IF;
                            END IF;
                        END IF;
                    END IF;
                END IF;
            END IF;
        END IF;
    END IF;

    -- 根据兑换比例扣除其他资源
    UPDATE user_info SET
        food2 = GREATEST(0, @food2 - food2_need),
        food = GREATEST(0, @food - food_need),
        oil2 = GREATEST(0, @oil2 - oil2_need),
        oil = GREATEST(0, @oil - oil_need),
        iron2 = GREATEST(0, @iron2 - iron2_need),
        iron = GREATEST(0, @iron - iron_need),
        rareEarth2 = GREATEST(0, @rareEarth2 - rareEarth2_need),
        rareEarth = GREATEST(0, @rareEarth - rareEarth_need),
        mojo = GREATEST(0, @mojo - mojo_need),
        flame = GREATEST(0, @flame - flame_need)
    WHERE id = p_id;

    INSERT INTO user_resource_deduct_records (`timestamp`, `user_id`, `flame`, `mojo`, `food`, `food2`, `oil`, `oil2`, `iron`,
                                                         `iron2`, `rareEarth`, `rareEarth2`)
    VALUES (unix_timestamp(), p_id, flame_need, mojo_need, food_need, food2_need, oil_need, oil2_need, iron_need, iron2_need, rareEarth_need, rareEarth2_need);

    SELECT 'Deduct resources finished';
END;