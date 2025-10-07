# بازی StarWars
<!-- ## منطق بازی
در این بازی یک هواپیما با استفاده از حسگر های موبایل کنترل می شود با چرخاندن موبایل جهت هواپیما تغییر می کند و با خم کردن موبایل شتاب آن تغییر می کند و در نتیجه مکان هواپیما تغییر می کند هواپیما گلوله هایی شلیک می کند که باید به دشمن ها برخورد کند و ساختمان هایی به عنوان مانع وجود دارند در صورتی که همه دشمن ها تمام شوند برنده می شود و اگر به دشمن ها برخورد کند بازنده می شود.
## کلاس ها
### کلاس GameEngine.java
وظیفه ی اصلی این کلاس مدیریت منطق بازی است. این کلاس اشیای بازی را ایجاد می کند و چرخه ی زمانی بازی را با استفاده از Handler و Runnable مدیریت می کند این کلاس بررسی می کند که هواپیما به دشمن و یا ساختمان برخورد کرده است یا نه همچنین بررسی می کند که گلوله به دشمن و یا ساختمان خورده است یا نه و در زمان شلیک گلوله ها را اضافه می کند.

### کلاس GameView.java
هدف این کلاس این است که رابط گرافیکی بازی را نمایش دهد و بین کاربر و منطق بازی و حسگر تعامل به وجود آورد عناصر بازی را نمایش می دهد و داده های حسگر را دریافت می کند و به هواپیما اعمال می کند همچنین لمس کاربر را نیز دریافت می کند و پیام بازی را نیز نمایش می دهد.

### کلاس Aircraft.java
این کلاس هواپیمای کاربر را مدل سازی می کند و رفتار و وضعیت فیزیکی هواپیما را نگه داری می کند تا بتوان آن را نمایش داد.

### کلاس Building
این کلاس برای پیاده سازی یک ساختمان یا مانع در بازی است.

### کلاس Bullet
این کلاس گلوله و رفتار آن را پیاده سازی می کند و گلوله در یک جهت با سرعت ثابت حرکت می کند و مسر گلوله با استفاده از زاویه ی شلیک محاسبه می شود.

### کلاس Enemy
این کلاس دشمن در بازی را پیاده سازی می کند.

### کلاس GameObject
این کلاس یک کلاس abstract است که ویژگی ها و رفتار مشترک بین آبجکت ها مانند موقعیت را پیاده سازی می کند بقیه کلاس های آبجکت ها از این کلاس ارث بری می کنند.

### کلاس FusedSensor
این کلاس وظیفه ترکیب داده های حسگر های موبایل (شتا‌ب سنج، ژیروسکوپ و مغناطیس سنج) را دارد تا حرکت و چرخش و زاویه موبایل را برای حرکت هواپیما به دست آورد این کلاس ابتدا با گرفتن چند نمونه اولیه حسگر ها را کالیبره می کند و با استفاده از محاسبات و فیلتر حرکت و چرخش موبایل را به دست می آورد.

### کلاس MeasurableSensor
این کلاس یک پیاده سازی ساده برای استفاده از حسگر های مویال مانند شتا‌ب سنج، ژیروسکوپ و مغناطیس سنج است و با استفاده از آن می توان وجود حسگر را چک کرد و دریافت داده ها را شروع و متوقف کرد و آن ها را ارسال کرد.

### کلاس SensorCalibrator
این کلاس برای کالیبره کردن حسگر ها است این کلاس با جمع آوری چند نمونه ی اولیه از خروجی حسگر ها و پیدا کردن مقدار انحراف و حساب کردن میانگین داده های حسگر ها را تصحیح می کند تا دقت افزایش پیدا کند.

### کلاس CollisionDetector
این تابع برای تشخیص برخورد بین اشیا است و دو روش دارد یک روش برخورد دایره ای است که فاصله ی مرکز های اشیا بررسی می شود و یک روش برخورد مستطیلی است که هم پوشانی مرز های گرافیکی اشیا بررسی می شود.

### کلاس Filter
این کلاس وظیفه محاسبه میانگین چرخش های زاویه ای با استفاده از Circular Moving Average را بر عهده دارد.

### کلاس Position
این کلاس یک ساختار برای نمایش دو بعدی موقعیت اشیا در صفحه است.

### کلاس SensorMathUtils
این کلاس دارای تعدادی تابع ریاضی برای پردازش داده های حسگر ها است.

### کلاس Main
این کلاس مسئول شروع اجرای برنامه است و به عنوان Activity اصلی اندروید عمل می کند هنگام راه اندازی اپلیکیشن اجرا می شود و ابتدا محیط بازی را راه اندازی می کند. -->
## منطق سنسور ها

### Measurable Sensor
برای پیاده سازی منطق سنسور ها ابتدا یک کلاس MeasurableSensor تعریف شد که در آن نوع سنسور گرفته می‌شود و با توجه به نوع آن، آن سنسور را ایجاد می‌کند سپس زمانی که مقدار sensor تغییر کند یک event ایجاد می‌کند که توسط یک listener در fusedSensor خوانده می‌شود.

### Fused Sensor
در این کلاس از 3 سنسور Gyroscope, accelerometer, magnetometer ایجاد می‌شود و در انتها مقادیر خود را emit می‌کند و در منطق بازی تغییرات رخ می‌دهد.

### Calibration + Filters + Diffusion
در ابتدای بازی و بعد از restart شدن آن با توجه به موقعیت تلفن همراه سنسور های کالیبره می‌شود. برای کالیبره کردن سنسور در محور z از سنسور ژیروسکوپ 200 سمپل گرفته می‌شود و میانگین آن به عنوان بایاس در نظر گرفته می‌شود. در ادامه داده ژیروسکوپ را از مقادیر بایاس کم می‌کنیم. پس از آن برای رفع drift در داده از فیلتر Complimentry استفاده شده که در آن مقدار آلفا را برابر مقدار جایرو با -1آلفا برابر مقداری که مگنتومتر میدهد جمع می‌کنیم تا دریفت را از بین ببریم. در انتها برای نرم شدن حرکت و همچنین جلوگیری از چرخش 360 در جه ای هواپیما در مرز بین 180و-180 از سینوس و تانژانت استفاده شد.

در محاسبه زاویه تلفن همراه از سنسور شتاب سنج استفاده شده. در آن با توجه به شتاب در هر زاویه و محاسبات ریاضی زاویه آن محسابه شده است.



### Perfetto Questions

# Q1
 در این  بازه سیستم عامل منتظر نمی ماند و کار های دیگرش را انجام می دهد تا دیتای سنسور آماده شود. وقتی دیتا آماده شد دوباره این نخ برنامه ریزیی می شود تا شروع به کار کند.

``` sql
SELECT
  t.name AS thread_name,
  p.name AS process_name,
  p.pid AS process_id,
  SUM(s.dur)/1e6 AS total_cpu_time_ms
FROM
  sched s
JOIN thread t USING (utid)
JOIN process p USING (upid)
WHERE
  s.ts BETWEEN (
    SELECT MIN(ts) FROM slice WHERE name = 'traceSensorChange'
  ) AND (
    SELECT MAX(ts + dur) FROM slice WHERE name = 'traceSensorChange'
  )
GROUP BY t.name, p.name, p.pid
ORDER BY total_cpu_time_ms DESC;
```

| thread_name      | process_name                                                        | process_id | total_cpu_time_ms |
|------------------|----------------------------------------------------------------------|------------|--------------------|
| swapper          | NULL                                                                 | 0          | 101.833541         |
| HeapTaskDaemon   | system_server                                                        | 1847       | 62.685002          |
| traced_probes    | /system/bin/traced_probes                                            | 1336       | 46.289461          |
| com.starwars     | com.starwars                                                         | 24807      | 40.864151          |
| cat              | cat                                                                  | 24854      | 35.392770          |
| MinusScreen Tas  | com.mi.globalminusscreen                                             | 22228      | 35.250697          |
| lowpool[13]      | com.google.android.gms                                               | 13415      | 33.801388          |
| binder:1847_18   | system_server                                                        | 1847       | 32.578002          |
| binder:1847_9    | system_server                                                        | 1847       | 29.434313          |
| getprop          | getprop                                                              | 24856      | 24.060999          |
| Jit thread pool  | com.google.android.googlequicksearchbox:search                       | 16976      | 19.470307          |
| RenderThread     | NULL                                                                 | 2929       | 17.727227          |
| surfaceflinger   | /system/bin/surfaceflinger                                           | 1240       | 17.677464          |
| binder:1847_4    | system_server                                                        | 1847       | 12.062149          |
| HwBinder:1150_2  | /vendor/bin/hw/android.hardware.graphics.composer@2.3-service        | 1150       | 9.426385           |
| logd.writer      | /system/bin/logd                                                     | 405        | 6.229302           |
| servicemanager   | /system/bin/servicemanager                                           | 410        | 5.695462           |
| RenderEngine     | /system/bin/surfaceflinger                                           | 1240       | 5.333000           |

# Q2


![image](https://github.com/user-attachments/assets/6a44f758-9f77-45c3-9987-cd26f94d80f3)

بنابراین نیاز داریم که به وسیله یک کوئری بررسی کنیم که آیا در این فاصله زمانی جایی عملیات wait در بین Slice ها وجود دارد یا خیر. برای این کار از کوئری زیر استفاده میکنیم:
```sql
WITH bounds AS (
  SELECT
    (SELECT ts + dur FROM slice WHERE name LIKE '%Choreographer#doFrame%' ORDER BY ts DESC LIMIT 1) AS end_choreographer,
    (SELECT ts FROM slice WHERE name = 'traceFilter' ORDER BY ts ASC LIMIT 1) AS start_trace_filter
),


wait_slices AS (
  SELECT
    s.ts,
    s.dur,
    s.name,
    t.name AS thread_name,
    p.name AS process_name
  FROM slice s
  JOIN thread_track tt ON s.track_id = tt.id
  JOIN thread t ON tt.utid = t.utid
  JOIN process p ON t.upid = p.upid,
  bounds b
  WHERE s.ts BETWEEN b.end_choreographer AND b.start_trace_filter
    AND (
      s.name LIKE '%wait%' OR
      s.name IN ('futex_wait', 'epoll_wait', 'nanosleep', 'poll', 'binder_transaction')
    )
)

SELECT * FROM wait_slices
ORDER BY ts;
```

خروجی به صورت زیر است :
![image](https://github.com/user-attachments/assets/5f04194c-f351-4dc6-ac17-d8a6f040dcfc)

این موضوع نشان میدهد که در برنامه ما ترد های گرافیکی منتظر خواندن مقادیر از sensor ها نمی مانند و کارشان مستقل انجام میشود. بنابراین انتظار مشغول نداریم



# Q3


``` sql
WITH win AS (
  SELECT
    MIN(ts) AS start_ts,
    MAX(ts + dur) AS end_ts
  FROM slice
  WHERE name = 'traceSensorChange'
),

sensor_utids AS (
  SELECT utid
  FROM thread
  WHERE name LIKE '%Sensor%'
     OR name LIKE '%sensors@%'
     OR name LIKE 'HwBinder:%sensor%'
),

gfx_utids AS (
  SELECT utid
  FROM thread
  WHERE name LIKE '%Render%'
     OR name LIKE '%surfaceflinger%'
     OR name LIKE '%HwComposer%'
     OR name LIKE '%RenderEngine%'
),

sensor_cpu_time AS (
  SELECT
    SUM(dur) AS sensor_dur_ns
  FROM sched, win
  WHERE utid IN (SELECT utid FROM sensor_utids)
    AND ts BETWEEN win.start_ts AND win.end_ts
),

gfx_cpu_time AS (
  SELECT
    SUM(dur) AS gfx_dur_ns
  FROM sched, win
  WHERE utid IN (SELECT utid FROM gfx_utids)
    AND ts BETWEEN win.start_ts AND win.end_ts
)

SELECT
  ROUND(sensor_dur_ns / 1e6, 3) AS sensor_cpu_time_ms,
  ROUND(gfx_dur_ns / 1e6, 3) AS graphics_cpu_time_ms,
  CASE
    WHEN sensor_dur_ns > gfx_dur_ns THEN 'Sensors used more CPU'
    WHEN sensor_dur_ns < gfx_dur_ns THEN 'Graphics used more CPU'
    ELSE 'Equal CPU usage'
  END AS conclusion
FROM sensor_cpu_time, gfx_cpu_time;
```

Result:

| sensor_cpu_time_ms | graphics_cpu_time_ms | conclusion             |
| ------------------ | -------------------- | ---------------------- |
| 4.797              | 45.114               | Graphics used more than CPU |



# Q4

![image](https://github.com/user-attachments/assets/0d220487-9b76-48c0-945e-986f890b8c6a)


``` sql
SELECT 
  (next_draw.ts + next_draw.dur) - (s.ts + s.dur) AS time_diff_ns
FROM slice s
JOIN slice next_draw
  ON next_draw.ts > (s.ts + s.dur)
  AND next_draw.name LIKE '%draw%'
WHERE s.id = 28494
ORDER BY next_draw.ts
LIMIT 1;
```

| sensor_cpu_time_ms |
| ------------------ |
| 3049846 ms            |


# Q5

``` sql
SELECT
  COUNT(*) AS num_calls,
  ROUND(AVG(dur)/1e6, 3) AS avg_duration_ms,
  ROUND(MIN(dur)/1e6, 3) AS min_duration_ms,
  ROUND(MAX(dur)/1e6, 3) AS max_duration_ms
FROM slice
WHERE name LIKE '%Filter%'
   OR name LIKE '%Average%'
   OR name LIKE '%filter%'
   OR name = 'circularMovingAverage';

```

| num_calls | avg_duration_ms | min_duration_ms | max_duration_ms |
| --------- | --------------- | --------------- | --------------- |
| 1557      | 0.021           | 0.004           | 4.187           |



## تصاویر از محیط بازی و شیوه کار آن
![photo_2025-05-16_00-07-26](https://github.com/user-attachments/assets/77aeafe8-79eb-42a4-923e-496c417e0331)
![photo_2025-05-16_00-07-28](https://github.com/user-attachments/assets/246b51d9-34bf-4a50-b419-600bd572cc9c)
![photo_2025-05-16_00-07-29](https://github.com/user-attachments/assets/e9fdfb47-0c73-463c-bed4-6b9fc9391fcb)
![photo_2025-05-16_00-07-30](https://github.com/user-attachments/assets/137228ce-0ef4-46da-98d3-1743b8fc365d)
