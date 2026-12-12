package com.camelgames.doomsdayserver.service;

import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.items.MaterialInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMaterial;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.rpc.RPCErrorType;
import com.google.common.collect.Lists;

public class MaterialService {

    public static MaterialService instance;

    private GameStorageManager storageManager;

    public MaterialService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(MaterialInfo material) {
        this.storageManager.create(material);
        CommonResponse.addCreateView(material.getUserId(), material.toView());
    }

    public void update(MaterialInfo material) {
        this.storageManager.update(material);
        CommonResponse.addUpdateView(material.getUserId(), material.toView());
    }

    public void delete(MaterialInfo material) {
        this.storageManager.delete(material);
        CommonResponse.addDeleteView(material.getUserId(), ViewMaterial.class, material.getId());
    }

    public MaterialInfo findById(long userId, long id) {
        return this.storageManager.get(MaterialInfo.class, userId, id);
    }

    public List<MaterialInfo> findByOwnerId(long userId) {
        return this.storageManager.query(MaterialInfo.class, userId);
    }

    public MaterialInfo findMaterial(long userId, int gid, int level) {
        List<MaterialInfo> materials = MaterialService.instance.findByOwnerId(userId);
        for (MaterialInfo material : materials) {
            if (material.getGid() == gid && material.getLevel() == level) {
                return material;
            }
        }
        return null;
    }

    public void hasEnough(long userId, int gid, int level, int num) {
        MaterialInfo material = findMaterial(userId, gid, level);
        Assertion.notNull(material, RPCErrorType.ErrorDataError, "user %d has no material %d, %d", userId, gid, level);
        Assertion.isTrue(material.getCount() >= num, RPCErrorType.ErrorDataError, "user %d material %d , %d, %d count not enough %d", userId, gid, level, material.getCount(), num);
    }

    public List<ViewMaterial> getMaterialViews(long userId) {
        List<ViewMaterial> list = Lists.newArrayList();
        List<MaterialInfo> materials = MaterialService.instance.findByOwnerId(userId);
        for (MaterialInfo temp : materials) {
            list.add(temp.toView());
        }
        return list;
    }
}
