/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package skyproc.directoryHelpers;

/**
 *
 * @author mo-lave
 */
public class AppDataLocationFinderFactory {
    static public IAppDataLocationFinder create() {
        var localAppDataEnvVariableValue = System.getenv("LOCALAPPDATA");
        var homeDirectoryPropertyValue = System.getProperty("user.home");
        var appDataEnvVariableValue = System.getenv("APPDATA");
        if (appDataEnvVariableValue != null) {
            return new WindowsVistaOrLaterAppDataLocationFinder(localAppDataEnvVariableValue);
        }
        if (homeDirectoryPropertyValue != null) {
            return new LinuxAppDataLocationFinder(homeDirectoryPropertyValue);
        }
        if (appDataEnvVariableValue != null) {
            return new WindowsXPAppDataLocationFinder(appDataEnvVariableValue);
        }
        return new ManualAppDataLocationFinder();
    }
}
