/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package skyproc.directoryHelpers;

import java.nio.file.Path;
import skyproc.Logger;

/**
 *
 * @author marc
 */
public class LinuxAppDataLocationFinder implements IAppDataLocationFinder {

    private final String homeDirectoryPropertyValue;

    public LinuxAppDataLocationFinder(String homeDirectoryPropertyValue) {
        this.homeDirectoryPropertyValue = homeDirectoryPropertyValue;
    }

    @Override
    public String Find(Logger logger) {
        final Path steamInWineGameInstallationPath = Path.of(this.homeDirectoryPropertyValue, ".local", "share", "Steam", "steamapps", "compatdata", "489830", "pfx", "drive_c", "users", "steamuser", "Appdata", "Local");
        return steamInWineGameInstallationPath.toString();
    }
    
}
