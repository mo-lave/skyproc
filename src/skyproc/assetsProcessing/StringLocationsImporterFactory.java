/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package skyproc.assetsProcessing;

import java.io.File;
import skyproc.SPGlobal;
import skyproc.SubStringPointer;

/**
 *
 * @author mo=lave
 */
public class StringLocationsImporterFactory {
    static public IStringLocationsImporter createImporter(SubStringPointer.Files file, String stringsFilePath) {
        File stringsFile = new File(SPGlobal.pathToDataFixed + stringsFilePath);
        if (stringsFile.isFile()) {
            return new LooseFilesStringLocationsImporter(file, stringsFilePath);
        }
        return new ArchiveStringLocationsImporter(file, stringsFilePath);
    }
}
