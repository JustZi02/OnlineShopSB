package leverx.homework.onlineshopsb;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAspectJAutoProxy
@EnableAsync
public class OnlineShopSbApplication {

	public static void main(String[] args) throws Exception {
		var context = SpringApplication.run(OnlineShopSbApplication.class, args);

		DemoRunner runner = context.getBean(DemoRunner.class);
		runner.run();
	}

}
