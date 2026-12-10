package spirestyle.ui.rooms;

import basemod.interfaces.PostUpdateSubscriber;
import spirestyle.ui.UiManager;
import spirestyle.ui.pages.CombatShellPage;
import spirestyle.ui.pages.EventPage;
import spirestyle.ui.pages.MapPage;
import spirestyle.ui.pages.RestPage;
import spirestyle.ui.pages.RewardPage;
import spirestyle.ui.pages.ShopPage;
import spirestyle.ui.pages.RoomChromePage;
import spirestyle.ui.pages.TreasurePage;

/** Shows/hides in-run room pages. UiDriver ticks and draws them. */
public final class RoomOverlay implements PostUpdateSubscriber {
    private RestPage rest;
    private TreasurePage treasure;
    private RoomChromePage chrome;
    private MapPage map;
    private ShopPage shop;
    private RewardPage reward;
    private CombatShellPage combat;
    private boolean mapShown;
    private boolean shopShown;
    private boolean rewardShown;
    private boolean combatShown;
    private EventPage event;
    private boolean eventShown;
    private boolean restShown;
    private boolean treasureShown;
    private boolean chromeShown;

    @Override
    public void receivePostUpdate() {
        boolean restActive = RestPage.isActive();
        if (restActive) {
            if (rest == null) {
                rest = new RestPage();
            }
            if (!restShown) {
                UiManager.show(rest);
                restShown = true;
            }
        } else if (restShown) {
            UiManager.hide(rest);
            restShown = false;
        }

        boolean treasureActive = TreasurePage.isActive();
        if (treasureActive) {
            if (treasure == null) {
                treasure = new TreasurePage();
            }
            if (!treasureShown) {
                UiManager.show(treasure);
                treasureShown = true;
            }
        } else if (treasureShown) {
            UiManager.hide(treasure);
            treasureShown = false;
        }

        boolean mapActive = MapPage.isActive();
        if (mapActive) {
            if (map == null) {
                map = new MapPage();
            }
            if (!mapShown) {
                UiManager.show(map);
                mapShown = true;
            }
        } else if (mapShown) {
            UiManager.hide(map);
            mapShown = false;
        }

        boolean combatActive = CombatShellPage.isActive();
        if (combatActive) {
            if (combat == null) {
                combat = new CombatShellPage();
            }
            if (!combatShown) {
                UiManager.show(combat);
                combatShown = true;
            }
        } else if (combatShown) {
            UiManager.hide(combat);
            combatShown = false;
        }

        boolean rewardActive = RewardPage.isActive();
        if (rewardActive) {
            if (reward == null) {
                reward = new RewardPage();
            }
            if (!rewardShown) {
                UiManager.show(reward);
                rewardShown = true;
            }
        } else if (rewardShown) {
            UiManager.hide(reward);
            rewardShown = false;
        }

        boolean shopActive = ShopPage.isActive();
        if (shopActive) {
            if (shop == null) {
                shop = new ShopPage();
            }
            if (!shopShown) {
                UiManager.show(shop);
                shopShown = true;
            }
        } else if (shopShown) {
            UiManager.hide(shop);
            shopShown = false;
        }

        boolean eventActive = EventPage.isActive();
        if (eventActive) {
            if (event == null) {
                event = new EventPage();
            }
            if (!eventShown) {
                UiManager.show(event);
                eventShown = true;
            }
        } else if (eventShown) {
            UiManager.hide(event);
            eventShown = false;
        }

        boolean chromeActive = RoomChromePage.isActive();
        if (chromeActive) {
            if (chrome == null) {
                chrome = new RoomChromePage();
            }
            if (!chromeShown) {
                UiManager.show(chrome);
                chromeShown = true;
            }
        } else if (chromeShown) {
            UiManager.hide(chrome);
            chromeShown = false;
        }
    }
}
