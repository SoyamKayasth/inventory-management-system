package com.business.inventory;

import java.io.*;
import java.net.ServerSocket;
import java.nio.file.*;
import java.util.UUID;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.postgresql.PostgreSQLContainer;

abstract class TestDatabase {
    static final String password = UUID.randomUUID()+"Aa1";
    static int localPort;
    static PostgreSQLContainer container;
    static final Path bin = Path.of(System.getenv().getOrDefault("IPMS_TEST_PG_BIN","C:/Program Files/PostgreSQL/18/bin"));

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) throws Exception {
        String url;
        if (Files.exists(bin.resolve("initdb.exe"))) {
            Path dir = Files.createTempDirectory("ipms-test-");
            int port;
            try(var socket = new ServerSocket(0)){port=socket.getLocalPort();}
            Path secret=Files.createTempFile("ipms-", ".tmp");
            try {
                Files.writeString(secret,password);
                run("initdb",null,"-D",dir.toString(),"-U","tester","-A","scram-sha-256","--pwfile="+secret,"-E","UTF8","--locale=C");
            } finally {Files.delete(secret);}
            run("pg_ctl",null,"-D",dir.toString(),"-l",dir.resolve("server.log").toString(),"-o","-h 127.0.0.1 -p "+port,"-w","start");
            Runtime.getRuntime().addShutdownHook(new Thread(()->{
                try {
                    run("pg_ctl",null,"-D",dir.toString(),"-m","fast","-w","stop");
                    try(var paths=Files.walk(dir)){
                        for(Path p:paths.sorted(java.util.Comparator.reverseOrder()).toList()) Files.delete(p);
                    }
                } catch(Exception e){System.err.println("Check disposable cluster "+dir);}
            }));
            url="jdbc:postgresql://127.0.0.1:"+port+"/postgres";
            localPort=port;
        } else {
            var pg = new PostgreSQLContainer("postgres:18").withUsername("tester").withPassword(password);
            pg.start();
            container=pg;
            url=pg.getJdbcUrl();
        }
        registry.add("spring.datasource.url",()->url);
        registry.add("spring.datasource.username",()->"tester");
        registry.add("spring.datasource.password",()->password);
        registry.add("BOOTSTRAP_USERNAME",()->"owner");
        registry.add("BOOTSTRAP_PASSWORD",()->password);
        registry.add("app.business.zone",()->"Asia/Kolkata");
    }

    static String restoreDrill() throws Exception {
        if(container!=null){
            for(String[] command:new String[][]{
                {"pg_dump","-U","tester","-Fc","-f","/tmp/drill.dump",container.getDatabaseName()},
                {"createdb","-U","tester","drill"},
                {"pg_restore","-U","tester","--exit-on-error","-d","drill","/tmp/drill.dump"}}) {
                if(container.execInContainer(command).getExitCode()!=0)throw new IOException("Restore drill failed");
            }
            return container.getJdbcUrl().replace("/"+container.getDatabaseName(),"/drill");
        }
        if(localPort==0)throw new IllegalStateException();
        Path dump=Files.createTempFile("ipms-drill-", ".dump");
        try {
            run("pg_dump",password,"-Fc","-f",dump.toString(),"postgres");
            run("createdb",password,"drill");
            run("pg_restore",password,"--exit-on-error","-d","drill",dump.toString());
        } finally { Files.deleteIfExists(dump); }
        return "jdbc:postgresql://127.0.0.1:"+localPort+"/drill";
    }

    static void run(String exe,String input,String... args) throws Exception {
        var command=new java.util.ArrayList<String>();
        command.add(bin.resolve(exe+".exe").toString());
        command.addAll(java.util.List.of(args));
        Path log=Files.createTempFile("ipms-process-", ".log");
        try {
            var builder=new ProcessBuilder(command).redirectErrorStream(true)
                .redirectOutput(exe.equals("pg_ctl")?ProcessBuilder.Redirect.DISCARD:ProcessBuilder.Redirect.to(log.toFile()));
            if(input!=null){
                builder.environment().put("PGPASSWORD",input);
                builder.environment().put("PGHOST","127.0.0.1");
                builder.environment().put("PGPORT",Integer.toString(localPort));
                builder.environment().put("PGUSER","tester");
                builder.environment().remove("PGSERVICE");
            }
            var p=builder.start();
            p.getOutputStream().close();
            if(!p.waitFor(90,java.util.concurrent.TimeUnit.SECONDS)||p.exitValue()!=0)
                throw new IOException(Files.readString(log));
        } finally {Files.deleteIfExists(log);}
    }
}
