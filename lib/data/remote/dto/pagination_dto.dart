class PaginationDto {
  const PaginationDto({
    required this.totalEntries,
    required this.pageSize,
    required this.currentPage,
    required this.prevPage,
    required this.nextPage,
  });

  factory PaginationDto.fromJson(Map<String, dynamic> json) => PaginationDto(
    totalEntries: json['total_entries'] as int,
    pageSize: json['page_size'] as int,
    currentPage: json['current_page'] as int,
    prevPage: json['prev_page'] as int?,
    nextPage: json['next_page'] as int?,
  );

  final int totalEntries;
  final int pageSize;
  final int currentPage;
  final int? prevPage;

  /// `null` significa "não há próxima página" — é a fonte da verdade do fim
  /// da lista, e o que vira `endReached` no state.
  final int? nextPage;
}
