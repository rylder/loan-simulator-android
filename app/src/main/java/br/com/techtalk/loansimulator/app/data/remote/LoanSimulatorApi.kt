package br.com.techtalk.loansimulator.app.data.remote

import br.com.techtalk.loansimulator.app.data.remote.dto.LoanConditionsDto
import br.com.techtalk.loansimulator.app.data.remote.dto.SimulationRequestDto
import br.com.techtalk.loansimulator.app.data.remote.dto.SimulationResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface LoanSimulatorApi {

    @GET("simulations/conditions")
    suspend fun getConditions(): LoanConditionsDto

    @GET("simulations")
    suspend fun getLatestSimulations(): List<SimulationResponseDto>

    @POST("simulations")
    suspend fun simulate(@Body request: SimulationRequestDto): SimulationResponseDto
}
