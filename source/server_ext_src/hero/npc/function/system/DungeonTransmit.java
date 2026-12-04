package hero.npc.function.system;

import hero.dungeon.Dungeon;
import hero.dungeon.service.DungeonConfig;
import hero.dungeon.DungeonDataModel;
import hero.dungeon.service.DungeonDataModelDictionary;
import hero.dungeon.service.DungeonServiceImpl;
import hero.effect.service.EffectServiceImpl;
import hero.group.Group;
import hero.group.service.GroupServiceImpl;
import hero.map.Map;
import hero.map.message.ResponseMapBottomData;
import hero.map.message.ResponseMapGameObjectList;
import hero.npc.Npc;
import hero.npc.detail.NpcHandshakeOptionData;
import hero.npc.function.BaseNpcFunction;
import hero.npc.function.ENpcFunctionType;
import hero.player.HeroPlayer;
import hero.share.message.Warning;
import hero.task.service.TaskServiceImpl;
import java.util.ArrayList;
import yoyo.core.queue.ResponseMessageQueue;
import yoyo.tools.YOYOInputStream;

public class DungeonTransmit extends BaseNpcFunction {
    private static final String[] MAIN_MENU_LIST = {
        "Tiến vào ( độ khó - Dễ )",
        "Tiến vào ( độ khó - Khó )"
    };

    private final int dungeonDataID;

    public DungeonTransmit(int npcID, int dungeonDataID) {
        super(npcID);
        this.dungeonDataID = dungeonDataID;
    }

    @Override
    public ENpcFunctionType getFunctionType() {
        return ENpcFunctionType.DUNGEON_TRANSMIT;
    }

    @Override
    public void initTopLayerOptionList() {
        for (int i = 0; i < MAIN_MENU_LIST.length; i++) {
            NpcHandshakeOptionData option = new NpcHandshakeOptionData();
            option.miniImageID = getMinMarkIconID();
            option.optionDesc = MAIN_MENU_LIST[i];
            option.functionMark = getFunctionType().value() * 100000 + i;
            optionList.add(option);
        }
    }

    @Override
    public void process(HeroPlayer player, byte state, int selection, YOYOInputStream input) throws Exception {
        int groupID = player.getGroupID();
        if (groupID <= 0) {
            warn(player, "Bạn đang đi phó bản 1 mình!");
        }

        DungeonDataModel model = DungeonDataModelDictionary.getInsatnce().get(dungeonDataID);
        if (model == null) {
            warn(player, "Dữ liệu phó bản lỗi");
            return;
        }

        int requiredLevel = model.level;
        if (selection != 0) {
            requiredLevel += ((DungeonConfig) DungeonServiceImpl.getInstance().getConfig())
                .difficult_addition_level;
        }
        if (player.getLevel() < requiredLevel) {
            warn(player, "Không đủ cấp");
            return;
        }

        int instanceGroupID;
        int leaderID;
        if (groupID > 0) {
            Group group = GroupServiceImpl.getInstance().getGroup(groupID);
            if (group == null || group.getLeader() == null || group.getLeader().player == null) {
                return;
            }
            instanceGroupID = group.getID();
            leaderID = group.getLeader().player.getUserID();
        } else {
            // Negative IDs keep solo instances isolated from real group instances.
            instanceGroupID = -player.getUserID();
            leaderID = player.getUserID();
        }

        byte difficulty = (byte) (selection == 0 ? 1 : 2);
        Dungeon dungeon = DungeonServiceImpl.getInstance().tryEnterDungeon(
            player, model, difficulty, instanceGroupID, leaderID);
        if (dungeon == null) {
            return;
        }
        if (dungeon.isInFightingBoss()) {
            warn(player, "Thủ lĩnh đang chiến đấu, không thể tiến vào");
            return;
        }

        Map entranceMap = dungeon.getEntranceMap();
        player.setCellX(entranceMap.getBornX());
        player.setCellY(entranceMap.getBornY());
        ResponseMessageQueue queue = ResponseMessageQueue.getInstance();
        int queueIndex = player.getMsgQueueIndex();
        queue.put(queueIndex, new ResponseMapBottomData(player, entranceMap, player.where()));
        queue.put(queueIndex, new ResponseMapGameObjectList(
            player.getLoginInfo().clientType, entranceMap));
        player.gotoMap(entranceMap);
        EffectServiceImpl.getInstance().sendEffectList(player, entranceMap);
        DungeonServiceImpl.getInstance().playerEnterDungeon(player.getUserID(), dungeon);

        Npc escortTarget = player.getEscortTarget();
        if (escortTarget != null) {
            TaskServiceImpl.getInstance().endEscortNpcTask(player, escortTarget);
        }
    }

    @Override
    public ArrayList<NpcHandshakeOptionData> getTopLayerOptionList(HeroPlayer player) {
        return optionList;
    }

    private static void warn(HeroPlayer player, String message) {
        ResponseMessageQueue.getInstance().put(
            player.getMsgQueueIndex(), new Warning(message));
    }
}
