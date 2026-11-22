import 'package:dio/dio.dart';
import 'package:get_it/get_it.dart';
import 'package:pretty_dio_logger/pretty_dio_logger.dart';

import '../config/app_config.dart';
import '../network/auth_interceptor.dart';
import '../../data/datasources/sudoku_remote_data_source.dart';
import '../../data/repositories/sudoku_repository_impl.dart';
import '../../domain/repositories/sudoku_repository.dart';
import '../../domain/usecases/generate_sudoku.dart';

final getIt = GetIt.instance;

void setupDependencies() {
  final dio = Dio(BaseOptions(
    baseUrl: 'https://api.api-ninjas.com/v1',
    connectTimeout: const Duration(seconds: 15),
    receiveTimeout: const Duration(seconds: 15),
    sendTimeout: const Duration(seconds: 15),
    responseType: ResponseType.json,
    headers: {'Accept': 'application/json'},
  ));

  dio.interceptors.add(AuthInterceptor(AppConfig.apiKey));
  dio.interceptors.add(PrettyDioLogger(
    requestHeader: true,
    requestBody: true,
    responseHeader: false,
    responseBody: true,
    error: true,
    compact: true,
  ));

  getIt.registerSingleton<Dio>(dio);
  getIt.registerLazySingleton<SudokuRemoteDataSource>(
    () => SudokuRemoteDataSourceImpl(getIt<Dio>()),
  );
  getIt.registerLazySingleton<SudokuRepository>(
    () => SudokuRepositoryImpl(getIt<SudokuRemoteDataSource>()),
  );
  getIt.registerLazySingleton(() => GenerateSudoku(getIt<SudokuRepository>()));
}
