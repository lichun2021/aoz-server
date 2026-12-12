package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.view.ArrayView;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewPackagePaymentItem extends MessageBase implements ArrayView {

    int leftTime;
    PackagePaymentConf conf;
    String text;
    String saleText;
    String packText;
    float price;
    int heroImageGid;


    @MessageField(name = "lt")
    public int getLeftTime() {
        return leftTime;
    }

    public void setLeftTime(int leftTime) {
        this.leftTime = leftTime;
    }

    @MessageField(name = "name")
    public String getName() {
        return conf == null ? null : conf.name;
    }

    @MessageField(name = "icon")
    public String getIcon() {
        return conf == null ? null : conf.icon;
    }

    @MessageField(name = "m")
    public Integer getMojo() {
        return conf == null ? null : conf.mojo;
    }

    @MessageField(name = "r")
    public List<Reward> getRewards() {
        return conf == null ? null : conf.rewards;
    }

    @MessageField(name = "a_r")
    public List<Reward> getAllianceRewards() {
        return (conf != null && conf.allianceRewards != null) ? conf.allianceRewards : null;
    }

    @MessageField(name = "dis")
    public Integer getDiscount() {
        return conf == null ? null : conf.discount;
    }

    @MessageField(name = "mail_ic")
    public String getMailIcon() {
        return conf == null ? null : conf.mailIcon;
    }

    @MessageField(name = "main_ui")
    public String getMainUIIcon() {
        return conf == null ? null : conf.mainUIIcon;
    }

    @MessageField(name = "pop_w")
    public Integer getPopWeight() {
        return conf == null ? null : conf.popWeight;
    }

    @MessageField(name = "txt")
    public String getText() {
        return text == null ? "" : text;
    }

    @MessageField(name = "s_txt")
    public String getSaleText() {
        return saleText == null ? "" : saleText;
    }

    @MessageField(name = "gid")
    public Integer getGid() {
        return conf == null ? null : conf.gid;
    }

    @MessageField(name = "p_ch")
    public String getPaymentChannel() {
        return conf == null ? null : conf.paymentChannel;
    }

    @MessageField(name = "pid")
    public String getProductId() {
        return conf == null ? null : conf.productId;
    }

    @MessageField(name = "p")
    public Float getPrice() {
        return price;
    }

    @MessageField(name = "t_q", comments = "titan品质的字段，如果这个字段为空或者没有数据则忽略。注意这里面的数值已经做了-1处理，和传给客户端的titan的advanceLevel直接对应")
    public List<Integer> getTitanQuality() {
        return conf != null ? conf.getTitanQualities() : null;
    }

    @MessageField(name = "w_q", comments = "fighter品质的字段，如果这个字段为空或者没有数据则忽略。注意这里面的数值已经做了-1处理，和传给客户端的fighter的advanceLevel直接对应")
    public List<Integer> getFighterQuality() {
        return conf != null ? conf.getFighterQualities() : null;
    }

    @Override
    public Object getUniqueKey() {
        return conf.gid;
    }

    public PackagePaymentConf getConf() {
        return conf;
    }

    public void setConf(PackagePaymentConf conf) {
        this.conf = conf;
    }

    public void setText(String text) {
        this.text = text;
    }

    public void setSaleText(String text) {
        this.saleText = text;
    }

    @MessageField(name = "ty")
    public Integer getType() {
        return conf == null ? 0 : conf.type;
    }

    @MessageField(name = "pt")
    public String getPackText() {
        return packText;
    }

    public void setPackText(String packText) {
        this.packText = packText;
    }

    public void setPrice(float price) {
        this.price = price;
    }

    @MessageField(name = "sh")
    public int getShowHot() {
        return conf == null ? 0 : conf.showHot;
    }

    @MessageField(name = "s_t")
    public Integer getShowTab() {
        return conf == null ? null : this.conf.getShowTab();
    }
    
    @MessageField(name = "h_i_g")
    public int getHeroImageGid() {
        return heroImageGid;
    }

    public void setHeroImageGid(int heroImageGid) {
        this.heroImageGid = heroImageGid;
    }
    
    @MessageField(name = "order")
    public int getOrder() {
        return conf == null ? 0 : conf.subIndex;
    }

    @MessageField(name = "f")
    public boolean isFree() {
        return conf == null ? false : conf.free;
    }

    protected Integer aozCoinPrice;

    @MessageField(name = "aoz_coin_p")
    public Integer getAOZCoinPrice() {
        return aozCoinPrice;
    }

    public void setAOZCoinPrice(Integer aozCoinPrice) {
        this.aozCoinPrice = aozCoinPrice;
    }

    @MessageField(name = "p_icon")
    public String getPackIcon() {
        return conf == null ? null : conf.packIcon;
    }
}
