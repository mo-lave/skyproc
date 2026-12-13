/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package skyproc.assetsProcessing;

import java.io.IOException;
import java.util.zip.DataFormatException;
import skyproc.Mod;
import skyproc.SPImporter;
import skyproc.SubStringPointer;

/**
 *
 * @author mo-lave
 */
public class ArchiveStringLocationsImporter implements IStringLocationsImporter {

    private final SubStringPointer.Files file;
    private final String stringsFilePath;

    ArchiveStringLocationsImporter(SubStringPointer.Files file, String stringsFilePath) {
        this.file = file;
        this.stringsFilePath = stringsFilePath;
    }

    @Override
    public StringAssetsReader createAssetsReader(Mod plugin, SPImporter spImporter) throws IOException, DataFormatException {
        return plugin.getStringAssetsReaderFromBSA(spImporter, stringsFilePath, file);
    }
    
}
