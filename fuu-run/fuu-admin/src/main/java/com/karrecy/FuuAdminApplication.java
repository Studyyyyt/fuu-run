package com.karrecy;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@Slf4j
public class FuuAdminApplication {

    public static void main(String[] args) {
        SpringApplication.run(FuuAdminApplication.class, args);
        log.info("(♥◠‿◠)ﾉﾞ  Fuu-Run启动成功   ლ(´ڡ`ლ)ﾞ");

    }

}
