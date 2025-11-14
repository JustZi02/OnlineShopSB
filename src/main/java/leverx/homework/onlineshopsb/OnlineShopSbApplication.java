package leverx.homework.onlineshopsb;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class OnlineShopSbApplication {

	public static void main(String[] args) throws Exception {
		var context = SpringApplication.run(OnlineShopSbApplication.class, args);

		DemoRunner runner = context.getBean(DemoRunner.class);
		runner.run();
	}

}
