/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package skyproc.directoryHelpers;

import skyproc.Logger;

/**
 *
 * @author marc
 */
public class WindowsXPAppDataLocationFinder implements IAppDataLocationFinder {

    private final String appDataEnvVariableValue;

    public WindowsXPAppDataLocationFinder(String appDataEnvVariableValue) {
        this.appDataEnvVariableValue = appDataEnvVariableValue;
    }

    @Override
    public String Find(Logger logger) {
        logger.logError("Can't locate local app data folder directly, probably running XP.");
        var appDataFolder = appDataEnvVariableValue;

        logger.logMain("APPDATA returned: ", appDataFolder, "     Shaving off the \\Application Data.");
        appDataFolder = appDataFolder.substring(0, appDataFolder.lastIndexOf("\\"));
        logger.logMain("path now reads: ", appDataFolder, "     appending \\Local Settings\\Application Data");
        appDataFolder = appDataFolder + "\\Local Settings\\Application Data";
        logger.logMain("path now reads: ", appDataFolder);
        return appDataFolder;
    }
    
}
