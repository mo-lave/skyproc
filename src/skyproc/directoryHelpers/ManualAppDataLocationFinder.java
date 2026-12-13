/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package skyproc.directoryHelpers;

import java.io.File;
import java.io.IOException;
import lev.Ln;
import skyproc.Logger;
import skyproc.SPGlobal;

/**
 *
 * @author mo-lave
 */
public class ManualAppDataLocationFinder implements IAppDataLocationFinder {

    public ManualAppDataLocationFinder() {
    }

    @Override
    public String Find(Logger logger) {
        try {
            return tryFind(logger);
        } catch (IOException ex) {
            return null;
        }
    }

    private String tryFind(Logger logger) throws IOException {
        logger.logError("Can't locate local app data folder.");
        var appDataFolder = Ln.manualFindFile(
                """
                                    your Plugins.txt file.
                                    This is usually found in your Local Application Data folder.
                                    You may need to turn on hidden folders to see it.""",
                new File(SPGlobal.pathToInternalFiles + "PluginsListLocation.txt")
        ).getPath();
        logger.logMain("Plugin.txt returned: ", appDataFolder, "     Shaving off the \\Plugins.txt.");
        appDataFolder = removeLastPathElement(appDataFolder);
        // Why: remove \\Skyrim so it can be added again below. Yep
        appDataFolder = removeLastPathElement(appDataFolder);
        
        return appDataFolder;
    }

    private String removeLastPathElement(String appDataFolder) {
        return appDataFolder.substring(0, appDataFolder.lastIndexOf("\\"));
    }
}
