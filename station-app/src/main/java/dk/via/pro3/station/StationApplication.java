package dk.via.pro3.station;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * One application for all three stations. Start it with the profile
 * station1, station2 or station3 to choose which station it is.
 */
@SpringBootApplication
@EnableScheduling
public class StationApplication
{
  public static void main(String[] args)
  {
    SpringApplication.run(StationApplication.class, args);
  }
}
