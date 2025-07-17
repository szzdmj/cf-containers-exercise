//> using scala 3.6
//> using platform native
//> using nativeVersion 0.4.17
//> using dep org.http4s::http4s-ember-server::0.23.30
//> using dep org.http4s::http4s-dsl::0.23.30
//> using dep com.armanbilge::epollcat::0.1.7

import cats.effect.*
import cats.effect.std.Env
import com.comcast.ip4s.*
import epollcat.EpollApp
import org.http4s.HttpRoutes
import org.http4s.dsl.io.*
import org.http4s.ember.server.*
import org.http4s.implicits.*

import scala.concurrent.duration.Duration

object Main extends EpollApp {
  def getDeploymentId: IO[Option[String]] =
    Env[IO].get("CLOUDFLARE_DEPLOYMENT_ID")

  val helloWorldService = HttpRoutes.of[IO] {
    case GET -> Root / "hello" / name =>
      for {
        depId <- getDeploymentId
        resp <- Ok(s"Hello, $name from Scala Native Container (${depId})!")
      } yield resp
  }

  def run(args: List[String]): IO[ExitCode] =
    EmberServerBuilder
      .default[IO]
      .withHost(ipv4"0.0.0.0")
      .withPort(port"8080")
      .withHttpApp(helloWorldService.orNotFound)
      .withShutdownTimeout(Duration(1, "second"))
      .build
      .use(_ => IO.println("Server started") >> IO.never)
      .onCancel(IO.println("Cancelling..."))
      .as(ExitCode.Success)
}
