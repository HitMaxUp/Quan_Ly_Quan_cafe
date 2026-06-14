package com.brewmaster.server;

import com.brewmaster.server.dao.AuditDAO;
import com.brewmaster.server.config.DatabaseConfig;
import com.brewmaster.server.config.SecurityConfig;
import com.brewmaster.server.config.ServerConfig;
import com.brewmaster.server.dao.EmployeeDAO;
import com.brewmaster.server.dao.InventoryDAO;
import com.brewmaster.server.dao.MenuDAO;
import com.brewmaster.server.dao.OrderDAO;
import com.brewmaster.server.dao.PaymentDAO;
import com.brewmaster.server.dao.TableDAO;
import com.brewmaster.server.dao.UserDAO;
import com.brewmaster.server.security.PasswordHasher;
import com.brewmaster.server.security.AesEncryptor;
import com.brewmaster.server.security.RoleValidator;
import com.brewmaster.server.security.SessionManager;
import com.brewmaster.server.service.AuditService;
import com.brewmaster.server.service.AuthService;
import com.brewmaster.server.service.CsvService;
import com.brewmaster.server.service.DashboardService;
import com.brewmaster.server.service.EmployeeService;
import com.brewmaster.server.service.InventoryService;
import com.brewmaster.server.service.MenuService;
import com.brewmaster.server.service.OrderService;
import com.brewmaster.server.service.PaymentService;
import com.brewmaster.server.service.TableService;
import com.brewmaster.server.socket.ClientConnectionManager;
import com.brewmaster.server.socket.RequestDispatcher;
import com.brewmaster.server.socket.TcpServer;
import com.brewmaster.server.socket.handler.CsvHandler;
import com.brewmaster.server.socket.handler.DashboardHandler;
import com.brewmaster.server.socket.handler.EmployeeHandler;
import com.brewmaster.server.socket.handler.InventoryHandler;
import com.brewmaster.server.socket.handler.LoginHandler;
import com.brewmaster.server.socket.handler.LogoutHandler;
import com.brewmaster.server.socket.handler.MenuHandler;
import com.brewmaster.server.socket.handler.OrderHandler;
import com.brewmaster.server.socket.handler.PaymentHandler;
import com.brewmaster.server.socket.handler.PingHandler;
import com.brewmaster.server.socket.handler.TableHandler;

public final class ServerMain {
    private ServerMain() {
    }

    public static void main(String[] args) {
        ServerConfig serverConfig = new ServerConfig();
        DatabaseConfig databaseConfig = new DatabaseConfig();
        SecurityConfig securityConfig = new SecurityConfig();
        UserDAO userDAO = new UserDAO(databaseConfig);
        EmployeeDAO employeeDAO = new EmployeeDAO(databaseConfig);
        MenuDAO menuDAO = new MenuDAO(databaseConfig);
        TableDAO tableDAO = new TableDAO(databaseConfig);
        OrderDAO orderDAO = new OrderDAO(databaseConfig);
        AuditDAO auditDAO = new AuditDAO(databaseConfig);
        PaymentDAO paymentDAO = new PaymentDAO(databaseConfig, auditDAO);
        InventoryDAO inventoryDAO = new InventoryDAO(databaseConfig);
        AuditService auditService = new AuditService(auditDAO);
        SessionManager sessionManager = new SessionManager();
        PasswordHasher passwordHasher = new PasswordHasher();
        AuthService authService = new AuthService(
                userDAO,
                passwordHasher,
                sessionManager,
                new RoleValidator(),
                auditService
        );
        MenuService menuService = new MenuService(menuDAO);
        TableService tableService = new TableService(tableDAO);
        OrderService orderService = new OrderService(orderDAO, auditService);
        PaymentService paymentService = new PaymentService(paymentDAO);
        InventoryService inventoryService = new InventoryService(inventoryDAO, auditService);
        DashboardService dashboardService = new DashboardService(databaseConfig, inventoryService);
        EmployeeService employeeService = new EmployeeService(
                employeeDAO,
                passwordHasher,
                new AesEncryptor(securityConfig.getAesSecret())
        );
        CsvService csvService = new CsvService(menuService, inventoryService, employeeService);

        RequestDispatcher dispatcher = new RequestDispatcher(
                new LoginHandler(authService),
                new LogoutHandler(authService),
                new PingHandler(),
                new MenuHandler(menuService, sessionManager),
                new TableHandler(tableService, sessionManager),
                new OrderHandler(orderService, sessionManager),
                new PaymentHandler(paymentService, sessionManager),
                new InventoryHandler(inventoryService, sessionManager),
                new DashboardHandler(dashboardService, sessionManager),
                new EmployeeHandler(employeeService, sessionManager),
                new CsvHandler(csvService, sessionManager)
        );
        TcpServer server = new TcpServer(serverConfig.getServerPort(), dispatcher, new ClientConnectionManager());
        server.start();
    }
}
