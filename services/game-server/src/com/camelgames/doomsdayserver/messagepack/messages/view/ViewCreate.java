package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.UnknownException;
import com.camelgames.doomsdayserver.configs.ViewAOZCoinExPaymentItem;
import com.camelgames.doomsdayserver.configs.ViewAOZCoinPaymentItem;
import com.camelgames.doomsdayserver.configs.ViewMojoPaymentItem;
import com.camelgames.doomsdayserver.configs.ViewNewLotteryPaymentConf;
import com.camelgames.doomsdayserver.configs.ViewPackagePaymentItem;
import com.camelgames.doomsdayserver.messagepack.messages.activity.*;
import com.camelgames.doomsdayserver.messagepack.messages.view.actcollectionfornewuser.ViewAcCumuLoginBuyItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.blackfriday.ViewBigHitBuyItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.blackfriday.ViewCumuLoginBuyItem;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTkWarItem;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyWarItem;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

import java.util.List;

@SuppressWarnings("rawtypes")
public class ViewCreate extends MessageBase {

    @MessageField(name = "buil")
    public List<ViewBuilding> buildings;

    @MessageField(name = "trps")
    public List<ViewTroop> troops;

    @MessageField(name = "r_trps")
    public List<ViewRallyTroop> rallyTroops;

    @MessageField(name = "acad_tech")
    public List<Integer> academyTech;

    @MessageField(name = "veh_tech")
    public List<Integer> vehicleTech;

    @MessageField(name = "d_tech")
    public List<Integer> defenceTowerTech;

    @MessageField(name = "effs")
    public List<Integer> techEffects;

    @MessageField(name = "tasks")
    public List<ViewTask> tasks;

    @MessageField(name = "mails")
    public List<ViewMail> mails;

    @MessageField(name = "items")
    public List<ViewItem> items;
    
    @MessageField(name = "valley_items")
    public List<ViewValleyWarItem> valleyItems;
    
    @MessageField(name = "tk_items")
    public List<ViewTkWarItem> tkItems;

    @MessageField(name = "abs")
    public List<ViewAllianceBattleTroop> allianceBattles;

    @MessageField(name = "chats")
    public List<ViewChat> chats;

    @MessageField(name = "ck_chats")
    public List<ViewCKChat> ckChats;

    @MessageField(name = "grp_acts")
    public List<CycleGroupActivityConfMessage> groupActConfs;

    @MessageField(name = "topics")
    public List<ViewTopic> topics;

    @MessageField(name = "wat")
    public List<ViewWatcher> watcher;

    @MessageField(name = "cityb")
    public List<ViewCityBuff> cityBuffs;

    @MessageField(name = "rtid")
    public Integer recommendTaskId;

    @MessageField(name = "user_tech")
    public List<Integer> userTech;

    @MessageField(name = "materials")
    public List<ViewMaterial> materials;

    @MessageField(name = "equips")
    public List<ViewEquip> equips;
    
    @MessageField(name = "diamonds")
    public List<ViewDiamond> diamonds;

    @MessageField(name = "wears")
    public List<Long> wears;

    @MessageField(name = "pack_p")
    public List<List<ViewPackagePaymentItem>> pacakgePaymentConfs;

    @MessageField(name = "mojo_p")
    public List<ViewMojoPaymentItem> mojoPaymentConfs;
    
    @MessageField(name = "aoz_coin_p")
    public List<ViewAOZCoinPaymentItem> aozCoinPaymentConfs;

    @MessageField(name = "aoz_coin_ex_p")
    public List<ViewAOZCoinExPaymentItem> aozCoinExPaymentConfs;

    @MessageField(name = "nlt_p")
    public List<ViewNewLotteryPaymentConf> newLotteryPaymentConfs;
    
    @MessageField(name = "mc")
    public List<ViewMonthCard> monthCard;

    @MessageField(name = "fund_p")
    public ViewFundCard fundCard;

    @MessageField(name = "f_p_b")
    public ViewFirstPurchasePayment firstPurchasePayment;

    @MessageField(name = "bp_p")
    public ViewBattlePassCard battlePassCard;

    @MessageField(name = "nbp_p")
    public ViewNewBattlePassCard newBattlePassCard;

    @MessageField(name = "d_b_i")
    public List<ViewHandOfMidasBuyItem> viewHandOfMidasBuyItems;

    @MessageField(name = "alli_b")
    public ViewAllianceBountyPayment allianceBountyPayment;

    @MessageField(name = "b_l_c_l", comments = "黑五暴击付费")
    public ViewBigHitBuyItem bigHitBuyItem;

    @MessageField(name = "b_l_b_h", comments = "黑五累登付费")
    public ViewCumuLoginBuyItem cumuLoginBuyItem;

    @MessageField(name = "a_c_b_h", comments = "新手累登付费")
    public ViewAcCumuLoginBuyItem acCumuLoginBuyItem;
    
    @MessageField(name = "val_war_p")
    public List<ViewValleyWarPayment> valleyWarPayment;

    @MessageField(name = "tk_w_p")
    public List<ViewTkWarPayment> tkWarPayment;

    @MessageField(name = "rw_p")
    public List<ViewRoyalWarPayment> royalWarPayment;

    @MessageField(name = "sw_p")
    public List<ViewSurvivalWarPayment> survivalWarPayments;

    @MessageField(name = "t_k_h_t_p", comments = "三国争霸充值菜单")
    public List<ViewTkHuntTreasurePayment> tkHuntTreasurePayments;
    
    @MessageField(name = "gp_alli_p")
    public List<ViewGroupPurchasingAlliancePayment> groupPurchasingAlliancePayment;
    
    @MessageField(name = "gp_svr_p")
    public List<ViewGroupPurchasingServerPayment> groupPurchasingServerPayment;
    
    @MessageField(name = "c_f_p")
    public ViewCatchFishPayment catchFishPay;
    
    @MessageField(name = "c_f_f_p")
    public List<ViewCatchFishFoodPayment> catchFishFoodPay;

    @MessageField(name = "c_h_p")
    public List<ViewCollectHeroPayment> collectHeroPayments;

    @MessageField(name = "cst_p")
    public List<ViewConstructPayment> constructPay;

    @MessageField(name = "l_d_p")
    public List<ViewLuckyDrawPayment> luckyDrawPayments;

    @MessageField(name = "stw_p")
    public List<ViewSTWarHospitalPayment> stWarHospitalPay;

    @MessageField(name = "mnp_p")
    public List<ViewMonopolyPayment> monopolyPay;

    @MessageField(name = "ut_p")
    public List<ViewUnrivaledTalentPayment> unrivaledTalentPay;
    
    @MessageField(name = "icw_p")
    public List<ViewInCityWarPayment> inCityWarPayments;
    
    @MessageField(name = "mcbp_p")
    public List<ViewMainCityBPPayment> mainCityBPPay;

    @MessageField(name = "forth_anni_bp")
    public ViewFourthAnniversaryBpPayment fourthAnniversaryBpPay;

    @MessageField(name = "t_p")
    public List<ViewTrialPayment> viewTrialPayments;

    @MessageField(name = "u_w_c_p")
    public ViewUraniumWishCardPayment viewUraniumWishCardPayment;

    @MessageField(name = "v_h_l_p")
    public List<ViewHeroLotteryPayment> viewHeroLotteryPayments;

    @MessageField(name = "v_f_a_g_f_p")
    public List<ViewFifthAnniversaryGiveFlowerPayment> viewFifthAnniversaryGiveFlowerPayment;

    @MessageField(name = "v_u_m_p")
    public List<ViewUnrivaledMonthlyPayment> viewUnrivaledMonthlyPayment;

    @MessageField(name = "v_s_b_p_p")
    public ViewSignBattlePassPayment viewSignBattlePassPayment;

    @MessageField(name = "v_e_w_p_p")
    public List<ViewExpeditionWarPreparePayment> viewExpeditionWarPreparePayment;

    @MessageField(name = "ticker")
    public List<ViewTicker> ticker;

    @MessageField(name = "tsl")
    public List<ViewTopicSimple> topicsSimple;

    @MessageField(name = "skills")
    public List<ViewSkill> skills;

    @MessageField(name = "tags")
    public List<ViewUserTag> tags;

    @MessageField(name = "topics_c")
    public List<ViewTopicComment> topicComments;

    @MessageField(name = "act_ex")
    public List<ActivityExhibitionItem> actExItems;

    @MessageField(name = "exp_no")
    public ViewActivityExpireNotification expireNotification;

    @MessageField(name = "act_exch")
    public List<ExchangeActivityMessage> actExchange;

    @MessageField(name = "act_lott")
    public List<LotteryActivityMessage> actLottery;

    @MessageField(name = "act_turn")
    public List<TurntableActivityMessage> actTurntable;

    @MessageField(name = "wars")
    public List<ViewCrossWarDeclareSimple> crossWars;

    @MessageField(name = "pet")
    public ViewPet pet;

    @MessageField(name = "pet_skill")
    public List<ViewPetSkill> petSkills;
    
    @MessageField(name = "titans")
    public List<ViewTitan> titans;

    @MessageField(name = "titan_skill")
    public List<ViewTitanSkill> titanSkills;
    
    @MessageField(name = "titan_skin")
    public List<ViewTitanSkin> titanSkins;

    @MessageField(name = "badges_items")
    public List<ViewBadgeItem> badgeItems;

    @MessageField(name = "badges_buffs")
    public List<ViewBadgeBuff> badgeBuffs;

    @MessageField(name = "c_c")
    public List<ViewCustomCard> customCards;

    @MessageField(name = "heros")
    public List<ViewHero> heros;

    @MessageField(name = "hero_skins")
    public List<ViewHeroSkin> heroSkins;
    
    @MessageField(name = "hero_s")
    public List<ViewHeroSkill> heroSkills;
    
    @MessageField(name="hero_a") // 英雄的超凡属性
    public List<ViewHeroSuperAttribute> heroSuperAttributes;
    
    @MessageField(name = "t_s_ids")
    public List<Integer> tutorShowIds;// 功能引导提示

    @MessageField(name = "w_c")
    public List<ViewWeekCard> weekCards;

    @MessageField(name = "zom_pets")
    public List<ViewZombiePet> zombiePets;

    @MessageField(name = "zombie_tech")
    public List<Integer> zombieTech;

    @MessageField(name = "zombie_gene", comments = "当前升级到的基因的配置表中的gid")
    public Integer zombieGene;

    @MessageField(name = "z_g_t_s", comments = "是否需要显示生化基因录像播放, 0:不需要,1:需要")
    public Integer zombieGeneTutorialState;

    @MessageField(name = "zombie_skills")
    public List<ViewZombiePetSkill> zombiePetSkills;
    
    @MessageField(name = "mat")
    public List<Integer> matrix;
    
    @MessageField(name = "armaments")
    public List<ViewArmament> armaments;
    
    @MessageField(name = "arma_slots")
    public List<ViewArmamentSlot> armamentSlots;
    
    @MessageField(name = "arma_skills")
    public List<ViewArmamentSkill> armamentSkills;
    
    @MessageField(name = "a_n_c")
    public List<Integer> armamentNextCertain;//距离下次必出好军备的次数
    
    @MessageField(name = "a_ach")
    public List<ViewArmamentAchevement> armamentAchevements;
    
    @MessageField(name = "a_c")
    public ViewArmamentCounter viewArmamentCounter;
    
    @MessageField(name = "deco")
    public List<ViewDecorateItem> decorateItems;
    
    @MessageField(name = "titan_equips")
    public List<ViewTitanEquip> titanEquips;
    
    @MessageField(name = "titan_equip_parts")
    public List<ViewTitanEquipPart> titanEquipParts;

    @MessageField(name = "t_i_g_t", comments = "AOZ 1.3.885 泰坦计划限时任务组")
    public List<ViewTimeLimitGroupTask> timeLimitGroupTasks;
    
    @MessageField(name = "titan_equip_skills")
    public List<ViewTitanEquipSkill> titanEquipSkills;
    
    @MessageField(name = "u_gm_s")
    public ViewUserGmSession userGmSession;
    
    @MessageField(name = "i_b_l")
    public List<ViewIconBox> iconBoxList;
    
    @MessageField(name = "c_s_l")
    public List<ViewChatSkin> chatSkinList;

    @MessageField(name = "f_s")
    public List<ViewFighter> fighters;

    @MessageField(name = "f_s_s")
    public List<ViewFighterSkin> fighterSkins;

    @MessageField(name = "f_k_s")
    public List<ViewFighterSkill> fighterSkills;

    @MessageField(name = "f_e_s")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCWarplaneExt.ViewFighterEquip> fighterEquips;

    @MessageField(name = "f_es_e")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCWarplaneExt.ViewFighterEquipSkill> fighterEquipSkills;
    
    List get(Class<? extends ArrayView> clazz) {
        if (clazz == ViewMonthCard.class) {
            if (monthCard == null)
                monthCard = Lists.newArrayList();
            return monthCard;
        }
        else if (clazz == ViewBuilding.class) {
            if (buildings == null)
                buildings = Lists.newArrayList();
            return buildings;
        } else if (clazz == ViewTroop.class) {
            if (troops == null)
                troops = Lists.newArrayList();
            return troops;
        } else if (clazz == ViewWeekCard.class) {
            if (weekCards == null)
                weekCards = Lists.newArrayList();
            return weekCards;
        } else if (clazz == ViewTask.class) {
            if (tasks == null)
                tasks = Lists.newArrayList();
            return tasks;
        } else if (clazz == ViewMail.class) {
            if (mails == null)
                mails = Lists.newArrayList();
            return mails;
        } else if (clazz == ViewAllianceBattleTroop.class) {
            if (allianceBattles == null)
                allianceBattles = Lists.newArrayList();
            return allianceBattles;
        } else if (clazz == ViewItem.class) {
            if (items == null)
                items = Lists.newArrayList();
            return items;
        } else if (clazz == ViewValleyWarItem.class) {
            if (valleyItems == null)
            	valleyItems = Lists.newArrayList();
            return valleyItems;
        } else if (clazz == ViewTkWarItem.class) {
            if (tkItems == null)
            	tkItems = Lists.newArrayList();
            return tkItems;
        } else if (clazz == ViewCKChat.class) {
            if (ckChats == null)
                ckChats = Lists.newArrayList();
            return ckChats;
        } else if (clazz == ViewChat.class) {
            if (chats == null)
                chats = Lists.newArrayList();
            return chats;
        } else if (clazz == CycleGroupActivityConfMessage.class) {
            if (groupActConfs == null)
                groupActConfs = Lists.newArrayList();
            return groupActConfs;
        } else if (clazz == ViewTopic.class) {
            if (topics == null)
                topics = Lists.newArrayList();
            return topics;
        } else if (clazz == ViewCityBuff.class) {
            if (cityBuffs == null)
                cityBuffs = Lists.newArrayList();
            return cityBuffs;
        } else if (clazz == ViewRallyTroop.class) {
            if (rallyTroops == null)
                rallyTroops = Lists.newArrayList();
            return rallyTroops;
        } else if (clazz == ViewWatcher.class) {
            if (watcher == null)
                watcher = Lists.newArrayList();
            return watcher;
        } else if (clazz == ViewMaterial.class) {
            if (materials == null)
                materials = Lists.newArrayList();
            return materials;
        } else if (clazz == ViewEquip.class) {
            if (equips == null)
                equips = Lists.newArrayList();
            return equips;
        } else if (clazz == ViewPackagePaymentItem.class) {
            if (pacakgePaymentConfs == null)
                pacakgePaymentConfs = Lists.newArrayList();
            return pacakgePaymentConfs;
        } else if (clazz == ViewMojoPaymentItem.class) {
            if (mojoPaymentConfs == null)
                mojoPaymentConfs = Lists.newArrayList();
            return mojoPaymentConfs;
        } else if (clazz == ViewAOZCoinPaymentItem.class) {
            if (aozCoinPaymentConfs == null) {
                aozCoinPaymentConfs = Lists.newArrayList(); 
            }
            return aozCoinPaymentConfs;
        } else if (clazz == ViewAOZCoinExPaymentItem.class) {
            if (aozCoinExPaymentConfs == null) {
                aozCoinExPaymentConfs = Lists.newArrayList();
            }
            return aozCoinExPaymentConfs;
        } else if (clazz == ViewNewLotteryPaymentConf.class) {
            if (newLotteryPaymentConfs == null)
                newLotteryPaymentConfs = Lists.newArrayList();
            return newLotteryPaymentConfs;
        } else if (clazz == ViewTicker.class) {
            if (this.ticker == null)
                ticker = Lists.newArrayList();
            return ticker;
        } else if (clazz == ViewTopicSimple.class) {
            if (topicsSimple == null)
                topicsSimple = Lists.newArrayList();
            return topicsSimple;
        } else if (clazz == ViewSkill.class) {
            if (skills == null)
                skills = Lists.newArrayList();
            return skills;
        } else if (clazz == ViewUserTag.class) {
            if (tags == null)
                tags = Lists.newArrayList();
            return tags;
        } else if (clazz == ViewTopicComment.class) {
            if (topicComments == null)
                topicComments = Lists.newArrayList();
            return topicComments;
        } else if (clazz == ActivityExhibitionItem.class) {
            if (actExItems == null) {
                actExItems = Lists.newArrayList();
            }
            return actExItems;
        } else if (clazz == ExchangeActivityMessage.class) {
            if (actExchange == null) {
                actExchange = Lists.newArrayList();
            }
            return actExchange;
        } else if (clazz == LotteryActivityMessage.class) {
            if (actLottery == null) {
                actLottery = Lists.newArrayList();
            }
            return actLottery;
        } else if (clazz == TurntableActivityMessage.class) {
            if (actTurntable == null) {
                actTurntable = Lists.newArrayList();
            }
            return actTurntable;
        } else if (clazz == ViewCrossWarDeclareSimple.class) {
            if (crossWars == null) {
                crossWars = Lists.newArrayList();
            }
            return crossWars;
        } else if (clazz == ViewPetSkill.class) {
            if (petSkills == null) {
                petSkills = Lists.newArrayList();
            }
            return petSkills;
        } else if (clazz == ViewBadgeItem.class) {
            if (badgeItems == null) {
                badgeItems = Lists.newArrayList();
            }
            return badgeItems;
        } else if (clazz == ViewBadgeBuff.class) {
            if (badgeBuffs == null) {
                badgeBuffs = Lists.newArrayList();
            }
            return badgeBuffs;
        } else if (clazz == ViewHero.class) {
            if (heros == null) {
                heros = Lists.newArrayList();
            }
            return heros;
        }else if(clazz == ViewHeroSkill.class){
            if(heroSkills == null){
                heroSkills = Lists.newArrayList();
            }
            return heroSkills;
        } else if (clazz == ViewDiamond.class) {
            if (diamonds == null)
                diamonds = Lists.newArrayList();
            return diamonds;
        } else if(clazz == ViewZombiePet.class) {
            if(zombiePets == null)
                zombiePets = Lists.newArrayList();
            return zombiePets;
        } else if (clazz == ViewZombiePetSkill.class) {
            if (zombiePetSkills == null) {
                zombiePetSkills = Lists.newArrayList();
            }
            return zombiePetSkills;
        }else if(clazz == ViewTitan.class) {
        	if(titans == null) {
        		titans = Lists.newArrayList();
        	}
        	return titans;
        }else if(clazz == ViewTitanSkill.class) {
        	if(titanSkills == null) {
        		titanSkills = Lists.newArrayList();
        	}
        	return titanSkills;
        }else if(clazz == ViewTitanSkin.class) {
        	if(titanSkins == null) {
        		titanSkins = Lists.newArrayList();
        	}
        	return titanSkins;
        }else if(clazz == ViewArmament.class) {
        	if(armaments == null) {
        		armaments = Lists.newArrayList();
        	}
        	return armaments;
        }
        else if(clazz == ViewArmamentSlot.class) {
        	if(armamentSlots == null) {
        		armamentSlots = Lists.newArrayList();
        	}
        	return armamentSlots;
        }
        else if(clazz == ViewArmamentSkill.class) {
        	if(armamentSkills == null) {
        		armamentSkills = Lists.newArrayList();
        	}
        	return armamentSkills;
        }
        else if(clazz == ViewArmamentAchevement.class) {
        	if(armamentAchevements == null) {
        		armamentAchevements = Lists.newArrayList();
        	}
        	return armamentAchevements;
        } else if (clazz == ViewDecorateItem.class) {
            if (decorateItems == null) {
                decorateItems = Lists.newArrayList();
            }
            return decorateItems;
        } 
        else if(clazz == ViewTitanEquip.class){
        	if(titanEquips == null) {
        		titanEquips = Lists.newArrayList();
        	}
        	return titanEquips;
        }
        else if(clazz == ViewTitanEquipPart.class){
        	if(titanEquipParts == null) {
        		titanEquipParts = Lists.newArrayList();
        	}
        	return titanEquipParts;
        }
        else if(clazz == ViewTitanEquipSkill.class){
        	if(titanEquipSkills == null) {
        		titanEquipSkills = Lists.newArrayList();
        	}
        	return titanEquipSkills;
        }
        else if (clazz == ViewFighter.class) {
            if (fighters == null) {
                fighters = Lists.newArrayList();
            }
            return fighters;
        }
        else if (clazz == ViewFighterSkill.class) {
            if (fighterSkills == null) {
                fighterSkills = Lists.newArrayList();
            }
            return fighterSkills;
        }
        else if (clazz == ViewHeroSkin.class) {
            if (heroSkins == null) {
                heroSkins = Lists.newArrayList();
            }
            return heroSkins;
        }
        else {
            throw new UnknownException("unsupported message type");
        }
    }

    public void add(ArrayView message) {
        if (message instanceof ActivityExhibitionItem) {
            ViewService.instance.setActivityRecommendStatus((ActivityExhibitionItem) message);
        }
        remove(message.getClass(), message.getUniqueKey());
        get(message.getClass()).add(message);
    }

    public void remove(Class<? extends ArrayView> clazz, Object uniqueKey) {
        List list = get(clazz);
        for (int i = 0; i < list.size(); i++) {
            ArrayView view = (ArrayView) list.get(i);
            if (view.getUniqueKey().equals(uniqueKey)) {
                list.remove(view);
                break;
            }
        }
    }

    public boolean contains(Class<? extends ArrayView> clazz, Object uniqueKey) {
        List list = get(clazz);
        for (int i = 0; i < list.size(); i++) {
            ArrayView view = (ArrayView) list.get(i);
            if (view.getUniqueKey().equals(uniqueKey)) {
                return true;
            }
        }
        return false;
    }

}
