package com.n3t.mobile.di

import com.n3t.mobile.data.repositories.AuthenRepository
import com.n3t.mobile.data.repositories.AuthenRepositoryImpl
import com.n3t.mobile.data.repositories.LicensePlateRepository
import com.n3t.mobile.data.repositories.LicensePlateRepositoryImpl
import com.n3t.mobile.data.repositories.PlaceRepository
import com.n3t.mobile.data.repositories.PlaceRepositoryImpl
import com.n3t.mobile.data.repositories.RoutingRepository
import com.n3t.mobile.data.repositories.RoutingRepositoryImpl
import com.n3t.mobile.data.repositories.StationRepository
import com.n3t.mobile.data.repositories.StationRepositoryImpl
import com.n3t.mobile.data.repositories.UserRepository
import com.n3t.mobile.data.repositories.UserRepositoryImpl
import com.n3t.mobile.data.repositories.LocationRepository
import com.n3t.mobile.data.repositories.LocationRepositoryImpl
import com.n3t.mobile.data.repositories.GeminiAiRepository
import com.n3t.mobile.data.repositories.GeminiAiRepositoryImpl
import com.n3t.mobile.data.repositories.TrackingRepository
import com.n3t.mobile.data.repositories.TrackingRepositoryImpl
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val repositoryModule = module {
    singleOf(::AuthenRepositoryImpl) { bind<AuthenRepository>() }
    singleOf(::LicensePlateRepositoryImpl) { bind<LicensePlateRepository>() }
    singleOf(::PlaceRepositoryImpl) { bind<PlaceRepository>() }
    singleOf(::RoutingRepositoryImpl) { bind<RoutingRepository>() }
    singleOf(::StationRepositoryImpl) { bind<StationRepository>() }
    singleOf(::UserRepositoryImpl) { bind<UserRepository>() }
    singleOf(::LocationRepositoryImpl) { bind<LocationRepository>() }
    singleOf(::GeminiAiRepositoryImpl) { bind<GeminiAiRepository>() }
    singleOf(::TrackingRepositoryImpl) { bind<TrackingRepository>() }
}
