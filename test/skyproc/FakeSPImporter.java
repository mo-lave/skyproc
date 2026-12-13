/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package skyproc;

import java.nio.file.Paths;

/**
 *
 * @author mo-lave
 */

public class FakeSPImporter extends SPImporter {
    public FakeSPImporter(String gameInstallationPath, String modManagerProfilePath) {
        super(gameInstallationPath, modManagerProfilePath);
    }
    
    static public SPImporter create() {
        final String gameInstallationPath = Paths.get("Validation Files", "TestGameInstallation").toString();
        final String modOrganizerProfilePath = Paths.get("Validation Files", "ModOrganizerTestInstance", "profiles", "Test").toString();
        
        return new FakeSPImporter(gameInstallationPath, modOrganizerProfilePath);
    }
}