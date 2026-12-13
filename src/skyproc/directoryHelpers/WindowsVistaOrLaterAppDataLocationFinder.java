/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package skyproc.directoryHelpers;

import skyproc.Logger;

/**
 *
 * @author mo-lave
 */
public class WindowsVistaOrLaterAppDataLocationFinder implements IAppDataLocationFinder {

    private final String localAppDataEnvVariableValue;

    public WindowsVistaOrLaterAppDataLocationFinder(String localAppDataEnvVariableValue) {
        this.localAppDataEnvVariableValue = localAppDataEnvVariableValue;
        
    }
    
    @Override
    public String Find(Logger logger) {
        return this.localAppDataEnvVariableValue;
    }
    
}
