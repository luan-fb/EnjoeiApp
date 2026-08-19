import 'package:enjoei_flutter/core/config/api_config.dart';

/// Monta a URL da foto a partir do `image_public_id` que a API devolve.
class ImageUrlBuilder {
  /// Default vem do `ApiConfig`, não de um literal repetido: assim o
  /// `--dart-define=PHOTO_BASE_URL=...` chega até aqui, e o call-site não
  /// precisa repassar o valor — que era o que o lint acusava como redundante.
  const ImageUrlBuilder({this.baseUrl = ApiConfig.photoBaseUrl});

  final String baseUrl;

  String build(String imagePublicId, {String size = '500x500'}) =>
      '$baseUrl/$size/$imagePublicId';
}
