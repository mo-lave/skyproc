/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package skyproc.assetsProcessing;

import java.io.File;
import java.io.IOException;
import java.util.zip.DataFormatException;
import lev.LInChannel;
import lev.LShrinkArray;
import skyproc.Mod;
import skyproc.SPGlobal;
import skyproc.SPImporter;
import skyproc.SubStringPointer;

/**
 *
 * @author mo-lave
 */
public class LooseFilesStringLocationsImporter implements IStringLocationsImporter {

    private final SubStringPointer.Files file;
    private final String stringsFilePath;

    LooseFilesStringLocationsImporter(SubStringPointer.Files file, String stringsFilePath) {
        this.file = file;
        this.stringsFilePath = stringsFilePath;
        
    }

    @Override
    public StringAssetsReader createAssetsReader(Mod plugin, SPImporter spImporter) throws IOException, DataFormatException {
        var stringsFile = new File(SPGlobal.pathToDataFixed + stringsFilePath);
        if (!stringsFile.isFile()) {
            return null;
        }
        var in = getLooseStringsFile(stringsFile);
        return new StringAssetsReader(in, stringsFilePath);
    }

    private LShrinkArray getLooseStringsFile(File stringsFile) {
        LInChannel looseStringsStream = new LInChannel(stringsFile);
        final int looseStringsHeaderSize = looseStringsStream.extractInt(0, 4);
        var looseStringsRecordsSize = looseStringsHeaderSize * 8 + 8;
        return new LShrinkArray(looseStringsStream.extractByteBuffer(4, looseStringsRecordsSize));
    }
    
}
