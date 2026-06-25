import 'package:cached_network_image/cached_network_image.dart';
import 'package:dio/dio.dart';
import 'package:fl_chart/fl_chart.dart';
import 'package:flutter/material.dart';
import 'package:intl/intl.dart';
import 'package:provider/provider.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'package:url_launcher/url_launcher.dart';

void main() => runApp(const FlutterFeatureApp());

class MetricsModel extends ChangeNotifier {
  final Dio _dio = Dio();
  int scans = 18;
  int highConfidence = 14;
  DateTime lastSync = DateTime.now();

  Future<void> refresh() async {
    try {
      await _dio.get('https://example.com/sbom-metrics');
    } catch (_) {
      // The demo keeps deterministic data when offline.
    }
    final prefs = await SharedPreferences.getInstance();
    scans = (prefs.getInt('scans') ?? scans) + 1;
    await prefs.setInt('scans', scans);
    lastSync = DateTime.now();
    notifyListeners();
  }
}

class FlutterFeatureApp extends StatelessWidget {
  const FlutterFeatureApp({Key? key}) : super(key: key);

  @override
  Widget build(BuildContext context) {
    return ChangeNotifierProvider(
      create: (_) => MetricsModel(),
      child: MaterialApp(
        title: 'Flutter SBOM Metrics',
        theme: ThemeData(primarySwatch: Colors.teal),
        home: const MetricsPage(),
      ),
    );
  }
}

class MetricsPage extends StatelessWidget {
  const MetricsPage({Key? key}) : super(key: key);

  @override
  Widget build(BuildContext context) {
    final model = context.watch<MetricsModel>();
    final formatter = DateFormat.Hms();

    return Scaffold(
      appBar: AppBar(title: const Text('Flutter SBOM Metrics')),
      body: ListView(
        padding: const EdgeInsets.all(20),
        children: [
          const Text(
            'Flutter module dependencies are intentionally present for Pub ecosystem SBOM detection.',
          ),
          const SizedBox(height: 18),
          SizedBox(
            height: 220,
            child: BarChart(
              BarChartData(
                titlesData: FlTitlesData(show: false),
                borderData: FlBorderData(show: false),
                barGroups: [
                  BarChartGroupData(x: 0, barRods: [BarChartRodData(toY: model.scans.toDouble(), color: Colors.teal)]),
                  BarChartGroupData(x: 1, barRods: [BarChartRodData(toY: model.highConfidence.toDouble(), color: Colors.amber)]),
                ],
              ),
            ),
          ),
          const SizedBox(height: 18),
          CachedNetworkImage(
            imageUrl: 'https://picsum.photos/640/260',
            height: 160,
            fit: BoxFit.cover,
            placeholder: (_, __) => const Center(child: CircularProgressIndicator()),
          ),
          const SizedBox(height: 18),
          Text('Last sync: ${formatter.format(model.lastSync)}'),
          const SizedBox(height: 12),
          ElevatedButton(
            onPressed: model.refresh,
            child: const Text('Refresh metrics'),
          ),
          TextButton(
            onPressed: () => launchUrl(Uri.parse('https://cyclonedx.org/')),
            child: const Text('Open CycloneDX'),
          ),
        ],
      ),
    );
  }
}
