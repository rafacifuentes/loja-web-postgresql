package br.edu.ifto.web.listener;

import br.edu.ifto.web.config.ConnectionFactory;

import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Date;

public class AppContextListener implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent event) {
        ServletContext context = event.getServletContext();
        context.setAttribute("inicioAplicacao", new Date());
        context.setAttribute("sessoesAtivas", 0);
        context.setAttribute("sessoesAtivasLock", new Object());

        try (Connection ignored = ConnectionFactory.getConnection()) {
            context.log("[POSTGRESQL] Conexão com o PostgreSQL validada durante a inicialização.");
        } catch (SQLException e) {
            context.log("[POSTGRESQL] Não foi possível conectar ao PostgreSQL durante a inicialização: " + e.getMessage(), e);
        }
    }
}
