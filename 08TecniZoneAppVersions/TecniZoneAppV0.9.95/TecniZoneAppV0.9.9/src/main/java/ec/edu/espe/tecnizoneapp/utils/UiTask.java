package ec.edu.espe.tecnizoneapp.utils;

import java.awt.Component;
import java.awt.Cursor;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javax.swing.SwingWorker;

/**
 * Ejecuta una operacion lenta (por ejemplo una consulta a MongoDB) fuera
 * del hilo de la interfaz para que la ventana no se congele.
 *
 * @author CodeX3Team, @ESPE
 */
public final class UiTask {

    private UiTask() {
    }

    public static <T> void run(
            Component window,
            Callable<T> work,
            Consumer<T> onSuccess,
            Consumer<Exception> onError,
            Component... toDisable) {

        window.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        for (Component c : toDisable) {
            c.setEnabled(false);
        }

        new SwingWorker<T, Void>() {

            @Override
            protected T doInBackground() throws Exception {
                return work.call();
            }

            @Override
            protected void done() {

                window.setCursor(Cursor.getDefaultCursor());

                for (Component c : toDisable) {
                    c.setEnabled(true);
                }

                try {

                    onSuccess.accept(get());

                } catch (java.util.concurrent.ExecutionException ex) {

                    Throwable cause = ex.getCause();

                    onError.accept(cause instanceof Exception
                            ? (Exception) cause
                            : new Exception(cause));

                } catch (InterruptedException ex) {

                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }
}
