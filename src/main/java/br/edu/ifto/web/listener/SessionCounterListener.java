package br.edu.ifto.web.listener;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpSessionEvent;
import javax.servlet.http.HttpSessionListener;

/** Mantém o contador de sessões de forma segura para requisições concorrentes. */
public class SessionCounterListener implements HttpSessionListener {
    @Override
    public void sessionCreated(HttpSessionEvent event) {
        atualizar(event.getSession().getServletContext(), 1);
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent event) {
        atualizar(event.getSession().getServletContext(), -1);
    }

    private void atualizar(ServletContext context, int delta) {
        Object lock = context.getAttribute("sessoesAtivasLock");
        if (lock == null) {
            synchronized (context) {
                lock = context.getAttribute("sessoesAtivasLock");
                if (lock == null) {
                    lock = new Object();
                    context.setAttribute("sessoesAtivasLock", lock);
                }
            }
        }
        synchronized (lock) {
            Integer atuais = (Integer) context.getAttribute("sessoesAtivas");
            int novoTotal = Math.max(0, (atuais == null ? 0 : atuais) + delta);
            context.setAttribute("sessoesAtivas", novoTotal);
        }
    }
}
