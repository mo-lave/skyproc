/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package skyproc;

/**
 *
 * @author mo-lave
 */
public class Logger {

    private final String header;

    Logger(String header) {
        this.header = header;
    }

    public void logError(String... messages) {
        SPGlobal.logError(header, messages);
    }

    public void logMain(String... messages) {
        SPGlobal.logMain(header, messages);
    }
    
}
