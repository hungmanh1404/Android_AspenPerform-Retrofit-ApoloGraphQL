package com.example.aspenperform.data.sources.remote.services
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.ApolloResponse
import com.example.aspenperform.CountriesQuery
import com.example.aspenperform.GetCountryWithCodeQuery

class CountryAPIService(private val graphQLService: ApolloClient) {

    suspend fun getAllCountries(): ApolloResponse<CountriesQuery.Data> =
        graphQLService.query(CountriesQuery()).execute()

    suspend fun getCountryDetail(code: String): ApolloResponse<GetCountryWithCodeQuery.Data> =
        graphQLService.query(GetCountryWithCodeQuery(code = code)).execute()
}
