/*
 * Copyright 2024 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package uk.gov.hmrc.perftests.bai

import io.gatling.core.Predef._
import io.gatling.http.Predef._
import io.gatling.http.request.builder.HttpRequestBuilder
import uk.gov.hmrc.performance.conf.ServicesConfiguration

object InsightsRequests extends ServicesConfiguration {

  val baseUrl: String = baseUrlFor("bank-account-insights-proxy")

  val checkWatchListThroughProxy: HttpRequestBuilder =
    http("Check if account is on watch list")
      .post(s"$baseUrl/check/insights")
      .header(HttpHeaderNames.ContentType, "application/json")
      .header(HttpHeaderNames.UserAgent, "bai-performance-tests")
      .body(StringBody("""|{
           |  "sortCode": "#{sortCode}",
           |  "accountNumber": "#{accountNumber}"
           |}
           |""".stripMargin))
      .asJson
      .check(status.is(200))
      .check(jsonPath("$.riskScore").is("#{riskScore}"))
      .check(jsonPath("$.reason").is("#{reason}"))

  val checkWatchListThroughProxyWithRoute: HttpRequestBuilder =
    http("Check if account is on watch list")
      .post(s"$baseUrl/bank-account-insights/check/insights")
      .header(HttpHeaderNames.ContentType, "application/json")
      .header(HttpHeaderNames.UserAgent, "bai-performance-tests")
      .body(StringBody("""|{
           |  "sortCode": "#{sortCode}",
           |  "accountNumber": "#{accountNumber}"
           |}
           |""".stripMargin))
      .asJson
      .check(status.is(200))
      .check(jsonPath("$.riskScore").is("#{riskScore}"))
      .check(jsonPath("$.reason").is("#{reason}"))

  val checkGraphInsightsThroughProxy: HttpRequestBuilder =
    http("Check account with graph insights")
      .post(s"$baseUrl/check/insights")
      .header(HttpHeaderNames.ContentType, "application/json")
      .header(HttpHeaderNames.UserAgent, "bai-performance-tests")
      .body(StringBody("""|{
           |  "sortCode": "#{sortCode}",
           |  "accountNumber": "#{accountNumber}",
           |  "includeGraphInsights": true
           |}
           |""".stripMargin))
      .asJson
      .check(status.is(200))
      .check(jsonPath("$.riskScore").is("#{riskScore}"))
      .check(jsonPath("$.reason").is("#{reason}"))
      .check(jsonPath("$.graphData.hops").is("#{hops}"))
      .check(jsonPath("$.graphData.avgHops").is("#{avgHops}"))
      .check(
        jsonPath("$.graphData.reasons[*]").findAll
          .transform(_.exists(_.contains("has been previously marked as Fraud.")))
          .is(true)
      )

  val checkGraphInsightsDisabledThroughProxy: HttpRequestBuilder =
    http("Check account with graph insights disabled")
      .post(s"$baseUrl/check/insights")
      .header(HttpHeaderNames.ContentType, "application/json")
      .header(HttpHeaderNames.UserAgent, "bai-performance-tests")
      .body(StringBody("""|{
           |  "sortCode": "#{sortCode}",
           |  "accountNumber": "#{accountNumber}",
           |  "includeGraphInsights": false
           |}
           |""".stripMargin))
      .asJson
      .check(status.is(200))
      .check(jsonPath("$.riskScore").is("#{riskScore}"))
      .check(jsonPath("$.reason").is("#{reason}"))
      .check(jsonPath("$.graphData").notExists)

  val checkUnavailableGraphDistanceThroughProxy: HttpRequestBuilder =
    http("Check account with unavailable graph distance")
      .post(s"$baseUrl/check/insights")
      .header(HttpHeaderNames.ContentType, "application/json")
      .header(HttpHeaderNames.UserAgent, "bai-performance-tests")
      .body(StringBody("""|{
           |  "sortCode": "#{sortCode}",
           |  "accountNumber": "#{accountNumber}",
           |  "includeGraphInsights": true
           |}
           |""".stripMargin))
      .asJson
      .check(status.is(200))
      .check(jsonPath("$.riskScore").is("#{riskScore}"))
      .check(jsonPath("$.reason").is("#{reason}"))
      .check(jsonPath("$.graphData.reasons[0]").exists)
      .check(jsonPath("$.graphData.hops").notExists)
}
