import 'package:flutter/material.dart';
import 'package:camera/camera.dart';

import '../main.dart';

class CameraPage extends StatefulWidget {
  const CameraPage({Key? key}) : super(key: key);

  @override
  State<CameraPage> createState() => _CameraPageState();
}

class _CameraPageState extends State<CameraPage> {
  late CameraController controller;
  double zoomLevel = 1;
  double minZoom = 1;
  double maxZoom = 2;
  @override
  void initState() {
    super.initState();
    controller = CameraController(cameras[0], ResolutionPreset.max);
    controller.initialize().then((_) {
      if (!mounted) {
        return;
      }
      setState(() {});
      _init();
    });
  }

  _init() async {
    minZoom = await controller.getMinZoomLevel();
    maxZoom = await controller.getMaxZoomLevel();
    zoomLevel = minZoom;
    setState(() {});
  }

  @override
  void dispose() {
    controller.dispose();
    super.dispose();
  }

  _takePicture() async {
    final file = await controller.takePicture();
    // filel
    final String path =
        '/storage/emulated/0/DCIM/CaptureApp/myscreen_${DateTime.now().toIso8601String()}.png';
    await file.saveTo(path);
    Navigator.pop(context, path);
  }

  @override
  Widget build(BuildContext context) {
    if (!controller.value.isInitialized) {
      return const Scaffold();
    }
    return Material(
      child: Stack(
        children: [
          MaterialApp(
              debugShowCheckedModeBanner: false,
              home: CameraPreview(controller)),
          Positioned.fill(
              right: 0,
              left: 0,
              bottom: 40,
              child: Align(
                alignment: Alignment.bottomCenter,
                child: Container(
                  margin: const EdgeInsets.only(bottom: 20),
                  child: FloatingActionButton(
                      child: const Icon(
                        Icons.camera,
                        color: Colors.white,
                      ),
                      backgroundColor: Colors.red,
                      onPressed: _takePicture),
                ),
              )),
          Positioned.fill(
            right: 0,
            child: Row(
              mainAxisAlignment: MainAxisAlignment.end,
              children: [
                Align(
                  alignment: Alignment.centerRight,
                  child: RotatedBox(
                    quarterTurns: 3,
                    child: SizedBox(
                      // height: 300,
                      width: 300,
                      child: Slider(
                          min: minZoom,
                          max: maxZoom,
                          value: zoomLevel,
                          onChanged: (value) async {
                            setState(() {
                              zoomLevel = value;
                            });
                            await controller.setZoomLevel(value);
                          }),
                    ),
                  ),
                ),
              ],
            ),
          ),
          GestureDetector(
            onTap: () {
              Navigator.pop(context);
            },
            child: const Material(
              color: Colors.transparent,
              child: SafeArea(
                  child: SizedBox(
                width: 40,
                height: 40,
                child: Icon(
                  Icons.arrow_back,
                  color: Colors.white,
                ),
              )),
            ),
          )
        ],
      ),
    );
  }
}
