package LibLoadOrder;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class GameSettings {
    private LibLOConstant constantID;
    private LibLOConstant loMethod;
    String masterFile;
    String appdataFolderName;
    String pluginsFolderName;
    String pluginsFileName;
    String gamePath;
    String pluginsPath;
    String loadorderPath;

    public GameSettings(int id, String gamePath, String localPath) {
        
        this.constantID = List.of(LibLOConstant.values())
                .stream()
                .filter(c -> c.getNumVal() == id)
                .findFirst()
                .get();
        
        this.gamePath = gamePath;

        if(null != constantID) switch (constantID) {
            case LIBLO_GAME_TES3:
                loMethod = LibLOConstant.LIBLO_METHOD_TIMESTAMP;
                masterFile = "Morrowind.esm";
                appdataFolderName = "";
                pluginsFolderName = "Data Files";
                pluginsFileName = "Morrowind.ini";
                break;
            case LIBLO_GAME_TES4:
                loMethod = LibLOConstant.LIBLO_METHOD_TIMESTAMP;
                masterFile = "Oblivion.esm";
                appdataFolderName = "Oblivion";
                pluginsFolderName = "Data";
                pluginsFileName = "plugins.txt";
                break;
            case LIBLO_GAME_TES5:
                loMethod = LibLOConstant.LIBLO_METHOD_TEXTFILE;
                masterFile = "Skyrim.esm";
                appdataFolderName = "Skyrim";
                pluginsFolderName = "Data";
                pluginsFileName = "plugins.txt";
                break;
            case LIBLO_GAME_TES5SE:
                loMethod = LibLOConstant.LIBLO_METHOD_ASTERISK;
                masterFile = "Skyrim.esm";
                appdataFolderName = "Skyrim Special Edition";
                pluginsFolderName = "Data";
                pluginsFileName = "plugins.txt";
                break;
            case LIBLO_GAME_FO3:
                loMethod = LibLOConstant.LIBLO_METHOD_TIMESTAMP;
                masterFile = "Fallout3.esm";
                appdataFolderName = "Fallout3";
                pluginsFolderName = "Data";
                pluginsFileName = "plugins.txt";
                break;
            case LIBLO_GAME_FNV:
                loMethod = LibLOConstant.LIBLO_METHOD_TIMESTAMP;
                masterFile = "FalloutNV.esm";
                appdataFolderName = "FalloutNV";
                pluginsFolderName = "Data";
                pluginsFileName = "plugins.txt";
                break;
            case LIBLO_GAME_FO4:
                loMethod = LibLOConstant.LIBLO_METHOD_ASTERISK;
                masterFile = "Fallout4.esm";
                appdataFolderName = "Fallout4";
                pluginsFolderName = "Data";
                pluginsFileName = "plugins.txt";
                break;
            default:
                break;
        }

        if (localPath.isEmpty())
        {
            initPaths(new File(getLocalAppDataPath(), appdataFolderName).getPath());
        }
        else
        {
            initPaths(localPath);
        }
    }

    public GameSettings(int id, String gamePath) {
        this(id, gamePath, "");
    }

    public int getId() {
        return constantID.getNumVal();
    }

    public int getLibespmId() {
        if(null == constantID) {
            return LibESPM.GameID.GAME_ID_SKYRIM.getNumVal();
        } else switch (constantID) {
            case LIBLO_GAME_TES3:
                return LibESPM.GameID.GAME_ID_MORROWIND.getNumVal();
            case LIBLO_GAME_TES4:
                return LibESPM.GameID.GAME_ID_OBLIVION.getNumVal();
            default:
                return LibESPM.GameID.GAME_ID_SKYRIM.getNumVal();
        }
    }

    public String getMasterFile() {
        return masterFile;
    }

    public int getLoadOrderMethod() {
        return loMethod.getNumVal();
    }

    public List<String> getImplicitlyActivePlugins() {
        
        var tes5SEimplicitlyActivePlugins = Arrays.asList(masterFile, "Update.esm","Dawnguard.esm","HearthFires.esm","Dragonborn.esm");
        
        return switch (this.constantID) {
            case LibLOConstant.LIBLO_GAME_TES5 -> Arrays.asList(masterFile, "Update.esm");
            case LibLOConstant.LIBLO_GAME_FO4 -> Arrays.asList(masterFile, "DLCRobot.esm","DLCworkshop01.esm","DLCCoast.esm","DLCworkshop02.esm","DLCworkshop03.esm","DLCNukaWorld.esm");
            case LibLOConstant.LIBLO_GAME_TES5SE -> tes5SEimplicitlyActivePlugins;
            case LibLOConstant.LIBLO_GAME_TES5AE -> tes5SEimplicitlyActivePlugins;
            default -> new ArrayList<>();
        };
    }

    public Boolean isImplicitlyActive(String pluginName) {
        List<String> implicitlyActivePlugins = getImplicitlyActivePlugins();
        return implicitlyActivePlugins.stream().filter(s -> s.equalsIgnoreCase(pluginName)).findFirst().isPresent();
    }

    public String getPluginsFolder() {
        return new File(gamePath, pluginsFolderName).getPath();
    }

    public String getActivePluginsFile() {
        return pluginsPath;
    }

    public String getLoadOrderFile() {
        return loadorderPath;
    }

    private void initPaths(String localPath) {
        if (constantID == LibLOConstant.LIBLO_GAME_TES3) {
            pluginsPath = new File(gamePath, pluginsFileName).getPath();
        }
        else {
            pluginsPath = new File(localPath , pluginsFileName).getPath();
            loadorderPath = new File(localPath , "loadorder.txt").getPath();
        }
    }

    private String getLocalAppDataPath() {
        return System.getenv("LOCALAPPDATA");
    }
}
