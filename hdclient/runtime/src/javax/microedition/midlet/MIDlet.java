package javax.microedition.midlet;

public abstract class MIDlet {
  protected MIDlet() {}
  protected abstract void startApp() throws MIDletStateChangeException;
  protected abstract void pauseApp();
  protected abstract void destroyApp(boolean u) throws MIDletStateChangeException;
  public final void notifyDestroyed() { lt.hd.Host.exit(); }
  public final void notifyPaused() {}
  public final void resumeRequest() {}
  public final String getAppProperty(String k) { return lt.hd.Host.prop(k); }
  public final boolean platformRequest(String u) throws javax.microedition.io.ConnectionNotFoundException {
    try { java.awt.Desktop.getDesktop().browse(new java.net.URI(u)); } catch (Exception e) { }
    return false;
  }
  public void hdStart() throws MIDletStateChangeException { startApp(); }
}
