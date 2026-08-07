/// Monta a URL da foto a partir do `image_public_id` que a API devolve.
class ImageUrlBuilder {
  const ImageUrlBuilder({this.baseUrl = 'https://photos.enjoei.com.br/public'});

  final String baseUrl;

  String build(String imagePublicId, {String size = '500x500'}) =>
      '$baseUrl/$size/$imagePublicId';
}
