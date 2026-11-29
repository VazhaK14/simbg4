/*
   Licensed to the Apache Software Foundation (ASF) under one or more
   contributor license agreements.  See the NOTICE file distributed with
   this work for additional information regarding copyright ownership.
   The ASF licenses this file to You under the Apache License, Version 2.0
   (the "License"); you may not use this file except in compliance with
   the License.  You may obtain a copy of the License at

       http://www.apache.org/licenses/LICENSE-2.0

   Unless required by applicable law or agreed to in writing, software
   distributed under the License is distributed on an "AS IS" BASIS,
   WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
   See the License for the specific language governing permissions and
   limitations under the License.
*/
$(document).ready(function() {

    $(".click-title").mouseenter( function(    e){
        e.preventDefault();
        this.style.cursor="pointer";
    });
    $(".click-title").mousedown( function(event){
        event.preventDefault();
    });

    // Ugly code while this script is shared among several pages
    try{
        refreshHitsPerSecond(true);
    } catch(e){}
    try{
        refreshResponseTimeOverTime(true);
    } catch(e){}
    try{
        refreshResponseTimePercentiles();
    } catch(e){}
});


var responseTimePercentilesInfos = {
        data: {"result": {"minY": 251.0, "minX": 0.0, "maxY": 5191.0, "series": [{"data": [[0.0, 251.0], [0.1, 259.0], [0.2, 260.0], [0.3, 261.0], [0.4, 262.0], [0.5, 263.0], [0.6, 264.0], [0.7, 264.0], [0.8, 264.0], [0.9, 264.0], [1.0, 265.0], [1.1, 265.0], [1.2, 265.0], [1.3, 266.0], [1.4, 266.0], [1.5, 266.0], [1.6, 266.0], [1.7, 266.0], [1.8, 267.0], [1.9, 267.0], [2.0, 267.0], [2.1, 267.0], [2.2, 268.0], [2.3, 268.0], [2.4, 268.0], [2.5, 268.0], [2.6, 268.0], [2.7, 268.0], [2.8, 269.0], [2.9, 269.0], [3.0, 269.0], [3.1, 269.0], [3.2, 269.0], [3.3, 269.0], [3.4, 270.0], [3.5, 270.0], [3.6, 270.0], [3.7, 270.0], [3.8, 270.0], [3.9, 270.0], [4.0, 270.0], [4.1, 270.0], [4.2, 271.0], [4.3, 271.0], [4.4, 271.0], [4.5, 271.0], [4.6, 271.0], [4.7, 271.0], [4.8, 271.0], [4.9, 272.0], [5.0, 272.0], [5.1, 272.0], [5.2, 272.0], [5.3, 272.0], [5.4, 272.0], [5.5, 272.0], [5.6, 272.0], [5.7, 272.0], [5.8, 272.0], [5.9, 273.0], [6.0, 273.0], [6.1, 273.0], [6.2, 273.0], [6.3, 273.0], [6.4, 273.0], [6.5, 273.0], [6.6, 273.0], [6.7, 274.0], [6.8, 274.0], [6.9, 274.0], [7.0, 274.0], [7.1, 274.0], [7.2, 274.0], [7.3, 274.0], [7.4, 274.0], [7.5, 274.0], [7.6, 274.0], [7.7, 274.0], [7.8, 275.0], [7.9, 275.0], [8.0, 275.0], [8.1, 275.0], [8.2, 275.0], [8.3, 275.0], [8.4, 275.0], [8.5, 275.0], [8.6, 275.0], [8.7, 276.0], [8.8, 276.0], [8.9, 276.0], [9.0, 276.0], [9.1, 276.0], [9.2, 276.0], [9.3, 276.0], [9.4, 276.0], [9.5, 276.0], [9.6, 276.0], [9.7, 276.0], [9.8, 276.0], [9.9, 276.0], [10.0, 277.0], [10.1, 277.0], [10.2, 277.0], [10.3, 277.0], [10.4, 277.0], [10.5, 277.0], [10.6, 277.0], [10.7, 277.0], [10.8, 277.0], [10.9, 278.0], [11.0, 278.0], [11.1, 278.0], [11.2, 278.0], [11.3, 278.0], [11.4, 278.0], [11.5, 278.0], [11.6, 278.0], [11.7, 278.0], [11.8, 278.0], [11.9, 278.0], [12.0, 278.0], [12.1, 278.0], [12.2, 279.0], [12.3, 279.0], [12.4, 279.0], [12.5, 279.0], [12.6, 279.0], [12.7, 279.0], [12.8, 279.0], [12.9, 279.0], [13.0, 279.0], [13.1, 279.0], [13.2, 279.0], [13.3, 280.0], [13.4, 280.0], [13.5, 280.0], [13.6, 280.0], [13.7, 280.0], [13.8, 280.0], [13.9, 280.0], [14.0, 280.0], [14.1, 280.0], [14.2, 280.0], [14.3, 280.0], [14.4, 280.0], [14.5, 280.0], [14.6, 280.0], [14.7, 280.0], [14.8, 281.0], [14.9, 281.0], [15.0, 281.0], [15.1, 281.0], [15.2, 281.0], [15.3, 281.0], [15.4, 281.0], [15.5, 281.0], [15.6, 281.0], [15.7, 281.0], [15.8, 281.0], [15.9, 281.0], [16.0, 282.0], [16.1, 282.0], [16.2, 282.0], [16.3, 282.0], [16.4, 282.0], [16.5, 282.0], [16.6, 282.0], [16.7, 282.0], [16.8, 282.0], [16.9, 282.0], [17.0, 282.0], [17.1, 282.0], [17.2, 282.0], [17.3, 283.0], [17.4, 283.0], [17.5, 283.0], [17.6, 283.0], [17.7, 283.0], [17.8, 283.0], [17.9, 283.0], [18.0, 283.0], [18.1, 283.0], [18.2, 283.0], [18.3, 283.0], [18.4, 283.0], [18.5, 283.0], [18.6, 284.0], [18.7, 284.0], [18.8, 284.0], [18.9, 284.0], [19.0, 284.0], [19.1, 284.0], [19.2, 284.0], [19.3, 284.0], [19.4, 284.0], [19.5, 284.0], [19.6, 284.0], [19.7, 284.0], [19.8, 284.0], [19.9, 284.0], [20.0, 284.0], [20.1, 284.0], [20.2, 285.0], [20.3, 285.0], [20.4, 285.0], [20.5, 285.0], [20.6, 285.0], [20.7, 285.0], [20.8, 285.0], [20.9, 285.0], [21.0, 285.0], [21.1, 285.0], [21.2, 285.0], [21.3, 285.0], [21.4, 286.0], [21.5, 286.0], [21.6, 286.0], [21.7, 286.0], [21.8, 286.0], [21.9, 286.0], [22.0, 286.0], [22.1, 286.0], [22.2, 286.0], [22.3, 286.0], [22.4, 286.0], [22.5, 286.0], [22.6, 286.0], [22.7, 286.0], [22.8, 286.0], [22.9, 286.0], [23.0, 287.0], [23.1, 287.0], [23.2, 287.0], [23.3, 287.0], [23.4, 287.0], [23.5, 287.0], [23.6, 287.0], [23.7, 287.0], [23.8, 287.0], [23.9, 287.0], [24.0, 287.0], [24.1, 287.0], [24.2, 287.0], [24.3, 288.0], [24.4, 288.0], [24.5, 288.0], [24.6, 288.0], [24.7, 288.0], [24.8, 288.0], [24.9, 288.0], [25.0, 288.0], [25.1, 288.0], [25.2, 288.0], [25.3, 288.0], [25.4, 288.0], [25.5, 288.0], [25.6, 288.0], [25.7, 288.0], [25.8, 288.0], [25.9, 288.0], [26.0, 289.0], [26.1, 289.0], [26.2, 289.0], [26.3, 289.0], [26.4, 289.0], [26.5, 289.0], [26.6, 289.0], [26.7, 289.0], [26.8, 289.0], [26.9, 289.0], [27.0, 289.0], [27.1, 289.0], [27.2, 289.0], [27.3, 289.0], [27.4, 289.0], [27.5, 290.0], [27.6, 290.0], [27.7, 290.0], [27.8, 290.0], [27.9, 290.0], [28.0, 290.0], [28.1, 290.0], [28.2, 290.0], [28.3, 290.0], [28.4, 290.0], [28.5, 290.0], [28.6, 290.0], [28.7, 290.0], [28.8, 290.0], [28.9, 290.0], [29.0, 290.0], [29.1, 290.0], [29.2, 290.0], [29.3, 290.0], [29.4, 291.0], [29.5, 291.0], [29.6, 291.0], [29.7, 291.0], [29.8, 291.0], [29.9, 291.0], [30.0, 291.0], [30.1, 291.0], [30.2, 291.0], [30.3, 291.0], [30.4, 291.0], [30.5, 291.0], [30.6, 291.0], [30.7, 292.0], [30.8, 292.0], [30.9, 292.0], [31.0, 292.0], [31.1, 292.0], [31.2, 292.0], [31.3, 292.0], [31.4, 292.0], [31.5, 292.0], [31.6, 292.0], [31.7, 292.0], [31.8, 292.0], [31.9, 292.0], [32.0, 292.0], [32.1, 292.0], [32.2, 292.0], [32.3, 292.0], [32.4, 292.0], [32.5, 293.0], [32.6, 293.0], [32.7, 293.0], [32.8, 293.0], [32.9, 293.0], [33.0, 293.0], [33.1, 293.0], [33.2, 293.0], [33.3, 293.0], [33.4, 293.0], [33.5, 293.0], [33.6, 293.0], [33.7, 293.0], [33.8, 294.0], [33.9, 294.0], [34.0, 294.0], [34.1, 294.0], [34.2, 294.0], [34.3, 294.0], [34.4, 294.0], [34.5, 294.0], [34.6, 294.0], [34.7, 294.0], [34.8, 294.0], [34.9, 294.0], [35.0, 294.0], [35.1, 294.0], [35.2, 294.0], [35.3, 294.0], [35.4, 295.0], [35.5, 295.0], [35.6, 295.0], [35.7, 295.0], [35.8, 295.0], [35.9, 295.0], [36.0, 295.0], [36.1, 295.0], [36.2, 295.0], [36.3, 295.0], [36.4, 295.0], [36.5, 295.0], [36.6, 296.0], [36.7, 296.0], [36.8, 296.0], [36.9, 296.0], [37.0, 296.0], [37.1, 296.0], [37.2, 296.0], [37.3, 296.0], [37.4, 296.0], [37.5, 296.0], [37.6, 296.0], [37.7, 296.0], [37.8, 296.0], [37.9, 296.0], [38.0, 296.0], [38.1, 296.0], [38.2, 296.0], [38.3, 297.0], [38.4, 297.0], [38.5, 297.0], [38.6, 297.0], [38.7, 297.0], [38.8, 297.0], [38.9, 297.0], [39.0, 297.0], [39.1, 297.0], [39.2, 297.0], [39.3, 297.0], [39.4, 297.0], [39.5, 298.0], [39.6, 298.0], [39.7, 298.0], [39.8, 298.0], [39.9, 298.0], [40.0, 298.0], [40.1, 298.0], [40.2, 298.0], [40.3, 298.0], [40.4, 298.0], [40.5, 298.0], [40.6, 298.0], [40.7, 298.0], [40.8, 298.0], [40.9, 299.0], [41.0, 299.0], [41.1, 299.0], [41.2, 299.0], [41.3, 299.0], [41.4, 299.0], [41.5, 299.0], [41.6, 299.0], [41.7, 299.0], [41.8, 299.0], [41.9, 299.0], [42.0, 299.0], [42.1, 300.0], [42.2, 300.0], [42.3, 300.0], [42.4, 300.0], [42.5, 300.0], [42.6, 300.0], [42.7, 300.0], [42.8, 300.0], [42.9, 300.0], [43.0, 300.0], [43.1, 300.0], [43.2, 300.0], [43.3, 300.0], [43.4, 300.0], [43.5, 300.0], [43.6, 301.0], [43.7, 301.0], [43.8, 301.0], [43.9, 301.0], [44.0, 301.0], [44.1, 301.0], [44.2, 301.0], [44.3, 301.0], [44.4, 301.0], [44.5, 301.0], [44.6, 301.0], [44.7, 301.0], [44.8, 302.0], [44.9, 302.0], [45.0, 302.0], [45.1, 302.0], [45.2, 302.0], [45.3, 302.0], [45.4, 302.0], [45.5, 302.0], [45.6, 302.0], [45.7, 302.0], [45.8, 302.0], [45.9, 302.0], [46.0, 303.0], [46.1, 303.0], [46.2, 303.0], [46.3, 303.0], [46.4, 303.0], [46.5, 303.0], [46.6, 303.0], [46.7, 303.0], [46.8, 303.0], [46.9, 303.0], [47.0, 304.0], [47.1, 304.0], [47.2, 304.0], [47.3, 304.0], [47.4, 304.0], [47.5, 304.0], [47.6, 304.0], [47.7, 304.0], [47.8, 304.0], [47.9, 304.0], [48.0, 304.0], [48.1, 305.0], [48.2, 305.0], [48.3, 305.0], [48.4, 305.0], [48.5, 305.0], [48.6, 305.0], [48.7, 305.0], [48.8, 305.0], [48.9, 305.0], [49.0, 306.0], [49.1, 306.0], [49.2, 306.0], [49.3, 306.0], [49.4, 306.0], [49.5, 306.0], [49.6, 306.0], [49.7, 306.0], [49.8, 306.0], [49.9, 306.0], [50.0, 306.0], [50.1, 306.0], [50.2, 307.0], [50.3, 307.0], [50.4, 307.0], [50.5, 307.0], [50.6, 307.0], [50.7, 307.0], [50.8, 307.0], [50.9, 308.0], [51.0, 308.0], [51.1, 308.0], [51.2, 308.0], [51.3, 308.0], [51.4, 308.0], [51.5, 308.0], [51.6, 308.0], [51.7, 308.0], [51.8, 308.0], [51.9, 309.0], [52.0, 309.0], [52.1, 309.0], [52.2, 309.0], [52.3, 309.0], [52.4, 309.0], [52.5, 309.0], [52.6, 309.0], [52.7, 310.0], [52.8, 310.0], [52.9, 310.0], [53.0, 310.0], [53.1, 310.0], [53.2, 310.0], [53.3, 310.0], [53.4, 310.0], [53.5, 310.0], [53.6, 311.0], [53.7, 311.0], [53.8, 311.0], [53.9, 311.0], [54.0, 311.0], [54.1, 311.0], [54.2, 311.0], [54.3, 312.0], [54.4, 312.0], [54.5, 312.0], [54.6, 312.0], [54.7, 312.0], [54.8, 312.0], [54.9, 312.0], [55.0, 312.0], [55.1, 313.0], [55.2, 313.0], [55.3, 313.0], [55.4, 313.0], [55.5, 313.0], [55.6, 313.0], [55.7, 313.0], [55.8, 314.0], [55.9, 314.0], [56.0, 314.0], [56.1, 314.0], [56.2, 314.0], [56.3, 314.0], [56.4, 315.0], [56.5, 315.0], [56.6, 315.0], [56.7, 315.0], [56.8, 315.0], [56.9, 316.0], [57.0, 316.0], [57.1, 316.0], [57.2, 316.0], [57.3, 316.0], [57.4, 316.0], [57.5, 317.0], [57.6, 317.0], [57.7, 317.0], [57.8, 317.0], [57.9, 317.0], [58.0, 318.0], [58.1, 318.0], [58.2, 318.0], [58.3, 318.0], [58.4, 319.0], [58.5, 319.0], [58.6, 319.0], [58.7, 319.0], [58.8, 320.0], [58.9, 320.0], [59.0, 320.0], [59.1, 320.0], [59.2, 320.0], [59.3, 321.0], [59.4, 321.0], [59.5, 321.0], [59.6, 322.0], [59.7, 322.0], [59.8, 322.0], [59.9, 322.0], [60.0, 323.0], [60.1, 323.0], [60.2, 323.0], [60.3, 323.0], [60.4, 324.0], [60.5, 324.0], [60.6, 324.0], [60.7, 325.0], [60.8, 325.0], [60.9, 325.0], [61.0, 326.0], [61.1, 326.0], [61.2, 327.0], [61.3, 327.0], [61.4, 327.0], [61.5, 328.0], [61.6, 328.0], [61.7, 328.0], [61.8, 329.0], [61.9, 329.0], [62.0, 330.0], [62.1, 330.0], [62.2, 330.0], [62.3, 331.0], [62.4, 331.0], [62.5, 332.0], [62.6, 332.0], [62.7, 332.0], [62.8, 333.0], [62.9, 333.0], [63.0, 334.0], [63.1, 334.0], [63.2, 335.0], [63.3, 335.0], [63.4, 336.0], [63.5, 336.0], [63.6, 337.0], [63.7, 337.0], [63.8, 338.0], [63.9, 338.0], [64.0, 339.0], [64.1, 340.0], [64.2, 340.0], [64.3, 341.0], [64.4, 341.0], [64.5, 342.0], [64.6, 343.0], [64.7, 343.0], [64.8, 344.0], [64.9, 345.0], [65.0, 346.0], [65.1, 346.0], [65.2, 347.0], [65.3, 348.0], [65.4, 349.0], [65.5, 349.0], [65.6, 350.0], [65.7, 351.0], [65.8, 351.0], [65.9, 352.0], [66.0, 353.0], [66.1, 353.0], [66.2, 354.0], [66.3, 355.0], [66.4, 355.0], [66.5, 356.0], [66.6, 357.0], [66.7, 358.0], [66.8, 359.0], [66.9, 359.0], [67.0, 360.0], [67.1, 360.0], [67.2, 361.0], [67.3, 362.0], [67.4, 363.0], [67.5, 363.0], [67.6, 364.0], [67.7, 365.0], [67.8, 366.0], [67.9, 366.0], [68.0, 367.0], [68.1, 368.0], [68.2, 369.0], [68.3, 369.0], [68.4, 370.0], [68.5, 371.0], [68.6, 371.0], [68.7, 372.0], [68.8, 373.0], [68.9, 374.0], [69.0, 375.0], [69.1, 376.0], [69.2, 376.0], [69.3, 377.0], [69.4, 378.0], [69.5, 379.0], [69.6, 380.0], [69.7, 381.0], [69.8, 382.0], [69.9, 382.0], [70.0, 383.0], [70.1, 384.0], [70.2, 385.0], [70.3, 386.0], [70.4, 386.0], [70.5, 387.0], [70.6, 388.0], [70.7, 389.0], [70.8, 390.0], [70.9, 391.0], [71.0, 391.0], [71.1, 392.0], [71.2, 393.0], [71.3, 394.0], [71.4, 394.0], [71.5, 395.0], [71.6, 395.0], [71.7, 396.0], [71.8, 396.0], [71.9, 397.0], [72.0, 398.0], [72.1, 399.0], [72.2, 399.0], [72.3, 400.0], [72.4, 401.0], [72.5, 402.0], [72.6, 402.0], [72.7, 403.0], [72.8, 404.0], [72.9, 404.0], [73.0, 405.0], [73.1, 406.0], [73.2, 407.0], [73.3, 407.0], [73.4, 408.0], [73.5, 409.0], [73.6, 410.0], [73.7, 410.0], [73.8, 411.0], [73.9, 412.0], [74.0, 413.0], [74.1, 414.0], [74.2, 415.0], [74.3, 415.0], [74.4, 416.0], [74.5, 417.0], [74.6, 418.0], [74.7, 419.0], [74.8, 420.0], [74.9, 421.0], [75.0, 422.0], [75.1, 422.0], [75.2, 423.0], [75.3, 424.0], [75.4, 425.0], [75.5, 426.0], [75.6, 427.0], [75.7, 428.0], [75.8, 428.0], [75.9, 429.0], [76.0, 431.0], [76.1, 431.0], [76.2, 432.0], [76.3, 433.0], [76.4, 434.0], [76.5, 435.0], [76.6, 436.0], [76.7, 436.0], [76.8, 437.0], [76.9, 438.0], [77.0, 439.0], [77.1, 440.0], [77.2, 440.0], [77.3, 441.0], [77.4, 442.0], [77.5, 443.0], [77.6, 444.0], [77.7, 445.0], [77.8, 446.0], [77.9, 447.0], [78.0, 449.0], [78.1, 449.0], [78.2, 450.0], [78.3, 451.0], [78.4, 452.0], [78.5, 453.0], [78.6, 454.0], [78.7, 455.0], [78.8, 456.0], [78.9, 457.0], [79.0, 458.0], [79.1, 460.0], [79.2, 461.0], [79.3, 462.0], [79.4, 463.0], [79.5, 465.0], [79.6, 465.0], [79.7, 466.0], [79.8, 468.0], [79.9, 470.0], [80.0, 470.0], [80.1, 471.0], [80.2, 473.0], [80.3, 475.0], [80.4, 475.0], [80.5, 477.0], [80.6, 479.0], [80.7, 480.0], [80.8, 481.0], [80.9, 481.0], [81.0, 482.0], [81.1, 483.0], [81.2, 483.0], [81.3, 484.0], [81.4, 485.0], [81.5, 486.0], [81.6, 486.0], [81.7, 487.0], [81.8, 488.0], [81.9, 489.0], [82.0, 489.0], [82.1, 490.0], [82.2, 491.0], [82.3, 492.0], [82.4, 493.0], [82.5, 494.0], [82.6, 496.0], [82.7, 498.0], [82.8, 499.0], [82.9, 500.0], [83.0, 501.0], [83.1, 502.0], [83.2, 504.0], [83.3, 505.0], [83.4, 506.0], [83.5, 508.0], [83.6, 509.0], [83.7, 510.0], [83.8, 512.0], [83.9, 513.0], [84.0, 515.0], [84.1, 515.0], [84.2, 517.0], [84.3, 518.0], [84.4, 519.0], [84.5, 521.0], [84.6, 523.0], [84.7, 524.0], [84.8, 526.0], [84.9, 528.0], [85.0, 529.0], [85.1, 530.0], [85.2, 531.0], [85.3, 532.0], [85.4, 534.0], [85.5, 535.0], [85.6, 536.0], [85.7, 538.0], [85.8, 539.0], [85.9, 540.0], [86.0, 541.0], [86.1, 543.0], [86.2, 544.0], [86.3, 545.0], [86.4, 546.0], [86.5, 547.0], [86.6, 548.0], [86.7, 549.0], [86.8, 551.0], [86.9, 552.0], [87.0, 554.0], [87.1, 555.0], [87.2, 556.0], [87.3, 558.0], [87.4, 559.0], [87.5, 561.0], [87.6, 562.0], [87.7, 563.0], [87.8, 565.0], [87.9, 567.0], [88.0, 567.0], [88.1, 568.0], [88.2, 570.0], [88.3, 572.0], [88.4, 573.0], [88.5, 574.0], [88.6, 575.0], [88.7, 576.0], [88.8, 579.0], [88.9, 580.0], [89.0, 581.0], [89.1, 583.0], [89.2, 585.0], [89.3, 587.0], [89.4, 590.0], [89.5, 593.0], [89.6, 596.0], [89.7, 598.0], [89.8, 600.0], [89.9, 602.0], [90.0, 604.0], [90.1, 605.0], [90.2, 608.0], [90.3, 609.0], [90.4, 610.0], [90.5, 612.0], [90.6, 614.0], [90.7, 616.0], [90.8, 617.0], [90.9, 619.0], [91.0, 621.0], [91.1, 625.0], [91.2, 627.0], [91.3, 630.0], [91.4, 633.0], [91.5, 637.0], [91.6, 639.0], [91.7, 641.0], [91.8, 644.0], [91.9, 646.0], [92.0, 650.0], [92.1, 653.0], [92.2, 655.0], [92.3, 658.0], [92.4, 661.0], [92.5, 665.0], [92.6, 668.0], [92.7, 670.0], [92.8, 671.0], [92.9, 675.0], [93.0, 678.0], [93.1, 680.0], [93.2, 681.0], [93.3, 682.0], [93.4, 684.0], [93.5, 686.0], [93.6, 687.0], [93.7, 690.0], [93.8, 694.0], [93.9, 699.0], [94.0, 703.0], [94.1, 706.0], [94.2, 711.0], [94.3, 714.0], [94.4, 717.0], [94.5, 720.0], [94.6, 725.0], [94.7, 730.0], [94.8, 734.0], [94.9, 739.0], [95.0, 742.0], [95.1, 745.0], [95.2, 750.0], [95.3, 757.0], [95.4, 761.0], [95.5, 766.0], [95.6, 769.0], [95.7, 773.0], [95.8, 779.0], [95.9, 783.0], [96.0, 790.0], [96.1, 796.0], [96.2, 805.0], [96.3, 812.0], [96.4, 819.0], [96.5, 827.0], [96.6, 834.0], [96.7, 839.0], [96.8, 850.0], [96.9, 860.0], [97.0, 866.0], [97.1, 880.0], [97.2, 890.0], [97.3, 902.0], [97.4, 912.0], [97.5, 922.0], [97.6, 928.0], [97.7, 937.0], [97.8, 954.0], [97.9, 968.0], [98.0, 975.0], [98.1, 985.0], [98.2, 1011.0], [98.3, 1033.0], [98.4, 1048.0], [98.5, 1077.0], [98.6, 1106.0], [98.7, 1113.0], [98.8, 1136.0], [98.9, 1161.0], [99.0, 1221.0], [99.1, 1279.0], [99.2, 1377.0], [99.3, 1439.0], [99.4, 1491.0], [99.5, 1600.0], [99.6, 1782.0], [99.7, 1846.0], [99.8, 1896.0], [99.9, 2020.0], [100.0, 5191.0]], "isOverall": false, "label": "Stress Test API Persediaan Request", "isController": false}], "supportsControllersDiscrimination": true, "maxX": 100.0, "title": "Response Time Percentiles"}},
        getOptions: function() {
            return {
                series: {
                    points: { show: false }
                },
                legend: {
                    noColumns: 2,
                    show: true,
                    container: '#legendResponseTimePercentiles'
                },
                xaxis: {
                    tickDecimals: 1,
                    axisLabel: "Percentiles",
                    axisLabelUseCanvas: true,
                    axisLabelFontSizePixels: 12,
                    axisLabelFontFamily: 'Verdana, Arial',
                    axisLabelPadding: 20,
                },
                yaxis: {
                    axisLabel: "Percentile value in ms",
                    axisLabelUseCanvas: true,
                    axisLabelFontSizePixels: 12,
                    axisLabelFontFamily: 'Verdana, Arial',
                    axisLabelPadding: 20
                },
                grid: {
                    hoverable: true // IMPORTANT! this is needed for tooltip to
                                    // work
                },
                tooltip: true,
                tooltipOpts: {
                    content: "%s : %x.2 percentile was %y ms"
                },
                selection: { mode: "xy" },
            };
        },
        createGraph: function() {
            var data = this.data;
            var dataset = prepareData(data.result.series, $("#choicesResponseTimePercentiles"));
            var options = this.getOptions();
            prepareOptions(options, data);
            $.plot($("#flotResponseTimesPercentiles"), dataset, options);
            // setup overview
            $.plot($("#overviewResponseTimesPercentiles"), dataset, prepareOverviewOptions(options));
        }
};

/**
 * @param elementId Id of element where we display message
 */
function setEmptyGraph(elementId) {
    $(function() {
        $(elementId).text("No graph series with filter="+seriesFilter);
    });
}

// Response times percentiles
function refreshResponseTimePercentiles() {
    var infos = responseTimePercentilesInfos;
    prepareSeries(infos.data);
    if(infos.data.result.series.length == 0) {
        setEmptyGraph("#bodyResponseTimePercentiles");
        return;
    }
    if (isGraph($("#flotResponseTimesPercentiles"))){
        infos.createGraph();
    } else {
        var choiceContainer = $("#choicesResponseTimePercentiles");
        createLegend(choiceContainer, infos);
        infos.createGraph();
        setGraphZoomable("#flotResponseTimesPercentiles", "#overviewResponseTimesPercentiles");
        $('#bodyResponseTimePercentiles .legendColorBox > div').each(function(i){
            $(this).clone().prependTo(choiceContainer.find("li").eq(i));
        });
    }
}

var responseTimeDistributionInfos = {
        data: {"result": {"minY": 1.0, "minX": 200.0, "maxY": 9171.0, "series": [{"data": [[600.0, 903.0], [700.0, 485.0], [800.0, 251.0], [900.0, 194.0], [1000.0, 83.0], [1100.0, 86.0], [1200.0, 40.0], [1300.0, 23.0], [1400.0, 39.0], [1500.0, 19.0], [1600.0, 13.0], [1700.0, 17.0], [1800.0, 39.0], [1900.0, 18.0], [2000.0, 3.0], [2100.0, 1.0], [2300.0, 1.0], [2200.0, 1.0], [2600.0, 1.0], [200.0, 9171.0], [4300.0, 2.0], [4600.0, 3.0], [300.0, 6595.0], [4900.0, 2.0], [5000.0, 7.0], [5100.0, 2.0], [400.0, 2323.0], [500.0, 1505.0]], "isOverall": false, "label": "Stress Test API Persediaan Request", "isController": false}], "supportsControllersDiscrimination": true, "granularity": 100, "maxX": 5100.0, "title": "Response Time Distribution"}},
        getOptions: function() {
            var granularity = this.data.result.granularity;
            return {
                legend: {
                    noColumns: 2,
                    show: true,
                    container: '#legendResponseTimeDistribution'
                },
                xaxis:{
                    axisLabel: "Response times in ms",
                    axisLabelUseCanvas: true,
                    axisLabelFontSizePixels: 12,
                    axisLabelFontFamily: 'Verdana, Arial',
                    axisLabelPadding: 20,
                },
                yaxis: {
                    axisLabel: "Number of responses",
                    axisLabelUseCanvas: true,
                    axisLabelFontSizePixels: 12,
                    axisLabelFontFamily: 'Verdana, Arial',
                    axisLabelPadding: 20,
                },
                bars : {
                    show: true,
                    barWidth: this.data.result.granularity
                },
                grid: {
                    hoverable: true // IMPORTANT! this is needed for tooltip to
                                    // work
                },
                tooltip: true,
                tooltipOpts: {
                    content: function(label, xval, yval, flotItem){
                        return yval + " responses for " + label + " were between " + xval + " and " + (xval + granularity) + " ms";
                    }
                }
            };
        },
        createGraph: function() {
            var data = this.data;
            var options = this.getOptions();
            prepareOptions(options, data);
            $.plot($("#flotResponseTimeDistribution"), prepareData(data.result.series, $("#choicesResponseTimeDistribution")), options);
        }

};

// Response time distribution
function refreshResponseTimeDistribution() {
    var infos = responseTimeDistributionInfos;
    prepareSeries(infos.data);
    if(infos.data.result.series.length == 0) {
        setEmptyGraph("#bodyResponseTimeDistribution");
        return;
    }
    if (isGraph($("#flotResponseTimeDistribution"))){
        infos.createGraph();
    }else{
        var choiceContainer = $("#choicesResponseTimeDistribution");
        createLegend(choiceContainer, infos);
        infos.createGraph();
        $('#footerResponseTimeDistribution .legendColorBox > div').each(function(i){
            $(this).clone().prependTo(choiceContainer.find("li").eq(i));
        });
    }
};


var syntheticResponseTimeDistributionInfos = {
        data: {"result": {"minY": 129.0, "minX": 0.0, "ticks": [[0, "Requests having \nresponse time <= 500ms"], [1, "Requests having \nresponse time > 500ms and <= 1,500ms"], [2, "Requests having \nresponse time > 1,500ms"], [3, "Requests in error"]], "maxY": 18106.0, "series": [{"data": [[0.0, 18106.0]], "color": "#9ACD32", "isOverall": false, "label": "Requests having \nresponse time <= 500ms", "isController": false}, {"data": [[1.0, 3592.0]], "color": "yellow", "isOverall": false, "label": "Requests having \nresponse time > 500ms and <= 1,500ms", "isController": false}, {"data": [[2.0, 129.0]], "color": "orange", "isOverall": false, "label": "Requests having \nresponse time > 1,500ms", "isController": false}, {"data": [], "color": "#FF6347", "isOverall": false, "label": "Requests in error", "isController": false}], "supportsControllersDiscrimination": false, "maxX": 2.0, "title": "Synthetic Response Times Distribution"}},
        getOptions: function() {
            return {
                legend: {
                    noColumns: 2,
                    show: true,
                    container: '#legendSyntheticResponseTimeDistribution'
                },
                xaxis:{
                    axisLabel: "Response times ranges",
                    axisLabelUseCanvas: true,
                    axisLabelFontSizePixels: 12,
                    axisLabelFontFamily: 'Verdana, Arial',
                    axisLabelPadding: 20,
                    tickLength:0,
                    min:-0.5,
                    max:3.5
                },
                yaxis: {
                    axisLabel: "Number of responses",
                    axisLabelUseCanvas: true,
                    axisLabelFontSizePixels: 12,
                    axisLabelFontFamily: 'Verdana, Arial',
                    axisLabelPadding: 20,
                },
                bars : {
                    show: true,
                    align: "center",
                    barWidth: 0.25,
                    fill:.75
                },
                grid: {
                    hoverable: true // IMPORTANT! this is needed for tooltip to
                                    // work
                },
                tooltip: true,
                tooltipOpts: {
                    content: function(label, xval, yval, flotItem){
                        return yval + " " + label;
                    }
                }
            };
        },
        createGraph: function() {
            var data = this.data;
            var options = this.getOptions();
            prepareOptions(options, data);
            options.xaxis.ticks = data.result.ticks;
            $.plot($("#flotSyntheticResponseTimeDistribution"), prepareData(data.result.series, $("#choicesSyntheticResponseTimeDistribution")), options);
        }

};

// Response time distribution
function refreshSyntheticResponseTimeDistribution() {
    var infos = syntheticResponseTimeDistributionInfos;
    prepareSeries(infos.data, true);
    if (isGraph($("#flotSyntheticResponseTimeDistribution"))){
        infos.createGraph();
    }else{
        var choiceContainer = $("#choicesSyntheticResponseTimeDistribution");
        createLegend(choiceContainer, infos);
        infos.createGraph();
        $('#footerSyntheticResponseTimeDistribution .legendColorBox > div').each(function(i){
            $(this).clone().prependTo(choiceContainer.find("li").eq(i));
        });
    }
};

var activeThreadsOverTimeInfos = {
        data: {"result": {"minY": 5.311475409836065, "minX": 1.79595342E12, "maxY": 74.4784353059178, "series": [{"data": [[1.79595354E12, 22.590163934426226], [1.79595402E12, 45.780865603644514], [1.79595342E12, 16.37655601659751], [1.7959536E12, 26.516145057128647], [1.79595408E12, 74.4784353059178], [1.79595348E12, 24.997452770112456], [1.79595396E12, 5.311475409836065], [1.79595366E12, 48.519149498150945]], "isOverall": false, "label": "API Persedian Stress Test", "isController": false}], "supportsControllersDiscrimination": false, "granularity": 60000, "maxX": 1.79595408E12, "title": "Active Threads Over Time"}},
        getOptions: function() {
            return {
                series: {
                    stack: true,
                    lines: {
                        show: true,
                        fill: true
                    },
                    points: {
                        show: true
                    }
                },
                xaxis: {
                    mode: "time",
                    timeformat: getTimeFormat(this.data.result.granularity),
                    axisLabel: getElapsedTimeLabel(this.data.result.granularity),
                    axisLabelUseCanvas: true,
                    axisLabelFontSizePixels: 12,
                    axisLabelFontFamily: 'Verdana, Arial',
                    axisLabelPadding: 20,
                },
                yaxis: {
                    axisLabel: "Number of active threads",
                    axisLabelUseCanvas: true,
                    axisLabelFontSizePixels: 12,
                    axisLabelFontFamily: 'Verdana, Arial',
                    axisLabelPadding: 20
                },
                legend: {
                    noColumns: 6,
                    show: true,
                    container: '#legendActiveThreadsOverTime'
                },
                grid: {
                    hoverable: true // IMPORTANT! this is needed for tooltip to
                                    // work
                },
                selection: {
                    mode: 'xy'
                },
                tooltip: true,
                tooltipOpts: {
                    content: "%s : At %x there were %y active threads"
                }
            };
        },
        createGraph: function() {
            var data = this.data;
            var dataset = prepareData(data.result.series, $("#choicesActiveThreadsOverTime"));
            var options = this.getOptions();
            prepareOptions(options, data);
            $.plot($("#flotActiveThreadsOverTime"), dataset, options);
            // setup overview
            $.plot($("#overviewActiveThreadsOverTime"), dataset, prepareOverviewOptions(options));
        }
};

// Active Threads Over Time
function refreshActiveThreadsOverTime(fixTimestamps) {
    var infos = activeThreadsOverTimeInfos;
    prepareSeries(infos.data);
    if(fixTimestamps) {
        fixTimeStamps(infos.data.result.series, 25200000);
    }
    if(isGraph($("#flotActiveThreadsOverTime"))) {
        infos.createGraph();
    }else{
        var choiceContainer = $("#choicesActiveThreadsOverTime");
        createLegend(choiceContainer, infos);
        infos.createGraph();
        setGraphZoomable("#flotActiveThreadsOverTime", "#overviewActiveThreadsOverTime");
        $('#footerActiveThreadsOverTime .legendColorBox > div').each(function(i){
            $(this).clone().prependTo(choiceContainer.find("li").eq(i));
        });
    }
};

var timeVsThreadsInfos = {
        data: {"result": {"minY": 308.7321637426903, "minX": 1.0, "maxY": 1838.672413793103, "series": [{"data": [[2.0, 734.7], [3.0, 621.0], [4.0, 340.35897435897436], [5.0, 373.90000000000003], [6.0, 350.0545454545453], [7.0, 334.62711864406776], [8.0, 345.34722222222234], [9.0, 368.9402985074626], [10.0, 361.2987012987013], [11.0, 357.7972972972974], [12.0, 338.011111111111], [13.0, 361.37755102040825], [14.0, 608.5157894736844], [15.0, 470.74774774774755], [16.0, 419.2118644067799], [17.0, 363.6898734177216], [18.0, 409.039603960396], [19.0, 459.4557823129251], [20.0, 397.8322147651006], [21.0, 385.1515151515152], [22.0, 382.04117647058825], [23.0, 352.1387559808613], [24.0, 379.83536585365846], [25.0, 320.65434343434316], [26.0, 390.6347826086956], [27.0, 391.88957055214723], [28.0, 424.2622950819671], [29.0, 412.52941176470597], [30.0, 412.8731343283583], [31.0, 410.4024390243902], [32.0, 345.0521739130435], [33.0, 494.48611111111114], [34.0, 461.97572815533994], [35.0, 369.2235294117648], [36.0, 389.4666666666664], [37.0, 364.4818652849741], [38.0, 365.59241706161157], [39.0, 348.0090497737557], [40.0, 392.29090909090905], [41.0, 401.43850267379673], [42.0, 363.7762557077625], [43.0, 368.6495726495725], [44.0, 431.2499999999997], [45.0, 349.2864077669901], [46.0, 390.7595419847328], [47.0, 340.84420289855063], [48.0, 366.4264150943398], [49.0, 404.6054687500002], [50.0, 308.7321637426903], [51.0, 374.1014492753626], [52.0, 381.53676470588243], [53.0, 456.72727272727275], [54.0, 481.63247863247864], [55.0, 415.8972602739726], [56.0, 485.4867256637167], [57.0, 594.3493975903615], [58.0, 595.4000000000001], [59.0, 1838.672413793103], [60.0, 522.3265306122448], [61.0, 502.8417266187052], [62.0, 453.51304347826067], [63.0, 526.4525547445253], [64.0, 552.8053097345135], [65.0, 566.7941176470588], [66.0, 425.8030303030304], [67.0, 491.40277777777766], [68.0, 529.7131782945736], [69.0, 555.9926470588234], [70.0, 501.6299212598426], [71.0, 562.0105263157897], [72.0, 583.1133333333335], [73.0, 759.979381443299], [74.0, 606.2500000000001], [75.0, 669.0], [76.0, 1101.7714285714285], [77.0, 1011.8450704225354], [78.0, 651.4651162790699], [79.0, 649.3333333333333], [80.0, 776.3720930232557], [81.0, 739.1099999999998], [82.0, 733.8468468468468], [83.0, 702.4999999999998], [84.0, 1030.9885057471265], [85.0, 748.9612403100775], [86.0, 882.5], [1.0, 554.0]], "isOverall": false, "label": "Stress Test API Persediaan Request", "isController": false}, {"data": [[41.548632427727256, 392.51679113025017]], "isOverall": false, "label": "Stress Test API Persediaan Request-Aggregated", "isController": false}], "supportsControllersDiscrimination": true, "maxX": 86.0, "title": "Time VS Threads"}},
        getOptions: function() {
            return {
                series: {
                    lines: {
                        show: true
                    },
                    points: {
                        show: true
                    }
                },
                xaxis: {
                    axisLabel: "Number of active threads",
                    axisLabelUseCanvas: true,
                    axisLabelFontSizePixels: 12,
                    axisLabelFontFamily: 'Verdana, Arial',
                    axisLabelPadding: 20,
                },
                yaxis: {
                    axisLabel: "Average response times in ms",
                    axisLabelUseCanvas: true,
                    axisLabelFontSizePixels: 12,
                    axisLabelFontFamily: 'Verdana, Arial',
                    axisLabelPadding: 20
                },
                legend: { noColumns: 2,show: true, container: '#legendTimeVsThreads' },
                selection: {
                    mode: 'xy'
                },
                grid: {
                    hoverable: true // IMPORTANT! this is needed for tooltip to work
                },
                tooltip: true,
                tooltipOpts: {
                    content: "%s: At %x.2 active threads, Average response time was %y.2 ms"
                }
            };
        },
        createGraph: function() {
            var data = this.data;
            var dataset = prepareData(data.result.series, $("#choicesTimeVsThreads"));
            var options = this.getOptions();
            prepareOptions(options, data);
            $.plot($("#flotTimesVsThreads"), dataset, options);
            // setup overview
            $.plot($("#overviewTimesVsThreads"), dataset, prepareOverviewOptions(options));
        }
};

// Time vs threads
function refreshTimeVsThreads(){
    var infos = timeVsThreadsInfos;
    prepareSeries(infos.data);
    if(infos.data.result.series.length == 0) {
        setEmptyGraph("#bodyTimeVsThreads");
        return;
    }
    if(isGraph($("#flotTimesVsThreads"))){
        infos.createGraph();
    }else{
        var choiceContainer = $("#choicesTimeVsThreads");
        createLegend(choiceContainer, infos);
        infos.createGraph();
        setGraphZoomable("#flotTimesVsThreads", "#overviewTimesVsThreads");
        $('#footerTimeVsThreads .legendColorBox > div').each(function(i){
            $(this).clone().prependTo(choiceContainer.find("li").eq(i));
        });
    }
};

var bytesThroughputOverTimeInfos = {
        data : {"result": {"minY": 437.1666666666667, "minX": 1.79595342E12, "maxY": 158745.6, "series": [{"data": [[1.79595354E12, 2557.7166666666667], [1.79595402E12, 92036.15], [1.79595342E12, 20210.0], [1.7959536E12, 42202.21666666667], [1.79595408E12, 41803.816666666666], [1.79595348E12, 98765.58333333333], [1.79595396E12, 1278.8833333333334], [1.79595366E12, 158745.6]], "isOverall": false, "label": "Bytes received per second", "isController": false}, {"data": [[1.79595354E12, 874.3333333333334], [1.79595402E12, 31461.666666666668], [1.79595342E12, 6908.666666666667], [1.7959536E12, 14426.5], [1.79595408E12, 14290.333333333334], [1.79595348E12, 33762.166666666664], [1.79595396E12, 437.1666666666667], [1.79595366E12, 54266.0]], "isOverall": false, "label": "Bytes sent per second", "isController": false}], "supportsControllersDiscrimination": false, "granularity": 60000, "maxX": 1.79595408E12, "title": "Bytes Throughput Over Time"}},
        getOptions : function(){
            return {
                series: {
                    lines: {
                        show: true
                    },
                    points: {
                        show: true
                    }
                },
                xaxis: {
                    mode: "time",
                    timeformat: getTimeFormat(this.data.result.granularity),
                    axisLabel: getElapsedTimeLabel(this.data.result.granularity) ,
                    axisLabelUseCanvas: true,
                    axisLabelFontSizePixels: 12,
                    axisLabelFontFamily: 'Verdana, Arial',
                    axisLabelPadding: 20,
                },
                yaxis: {
                    axisLabel: "Bytes / sec",
                    axisLabelUseCanvas: true,
                    axisLabelFontSizePixels: 12,
                    axisLabelFontFamily: 'Verdana, Arial',
                    axisLabelPadding: 20,
                },
                legend: {
                    noColumns: 2,
                    show: true,
                    container: '#legendBytesThroughputOverTime'
                },
                selection: {
                    mode: "xy"
                },
                grid: {
                    hoverable: true // IMPORTANT! this is needed for tooltip to
                                    // work
                },
                tooltip: true,
                tooltipOpts: {
                    content: "%s at %x was %y"
                }
            };
        },
        createGraph : function() {
            var data = this.data;
            var dataset = prepareData(data.result.series, $("#choicesBytesThroughputOverTime"));
            var options = this.getOptions();
            prepareOptions(options, data);
            $.plot($("#flotBytesThroughputOverTime"), dataset, options);
            // setup overview
            $.plot($("#overviewBytesThroughputOverTime"), dataset, prepareOverviewOptions(options));
        }
};

// Bytes throughput Over Time
function refreshBytesThroughputOverTime(fixTimestamps) {
    var infos = bytesThroughputOverTimeInfos;
    prepareSeries(infos.data);
    if(fixTimestamps) {
        fixTimeStamps(infos.data.result.series, 25200000);
    }
    if(isGraph($("#flotBytesThroughputOverTime"))){
        infos.createGraph();
    }else{
        var choiceContainer = $("#choicesBytesThroughputOverTime");
        createLegend(choiceContainer, infos);
        infos.createGraph();
        setGraphZoomable("#flotBytesThroughputOverTime", "#overviewBytesThroughputOverTime");
        $('#footerBytesThroughputOverTime .legendColorBox > div').each(function(i){
            $(this).clone().prependTo(choiceContainer.find("li").eq(i));
        });
    }
}

var responseTimesOverTimeInfos = {
        data: {"result": {"minY": 299.46721311475414, "minX": 1.79595342E12, "maxY": 714.8951855566706, "series": [{"data": [[1.79595354E12, 299.46721311475414], [1.79595402E12, 513.4091116173124], [1.79595342E12, 304.0705394190876], [1.7959536E12, 356.85643318430215], [1.79595408E12, 714.8951855566706], [1.79595348E12, 318.2479303757178], [1.79595396E12, 465.0327868852461], [1.79595366E12, 305.3952720549405]], "isOverall": false, "label": "Stress Test API Persediaan Request", "isController": false}], "supportsControllersDiscrimination": true, "granularity": 60000, "maxX": 1.79595408E12, "title": "Response Time Over Time"}},
        getOptions: function(){
            return {
                series: {
                    lines: {
                        show: true
                    },
                    points: {
                        show: true
                    }
                },
                xaxis: {
                    mode: "time",
                    timeformat: getTimeFormat(this.data.result.granularity),
                    axisLabel: getElapsedTimeLabel(this.data.result.granularity),
                    axisLabelUseCanvas: true,
                    axisLabelFontSizePixels: 12,
                    axisLabelFontFamily: 'Verdana, Arial',
                    axisLabelPadding: 20,
                },
                yaxis: {
                    axisLabel: "Average response time in ms",
                    axisLabelUseCanvas: true,
                    axisLabelFontSizePixels: 12,
                    axisLabelFontFamily: 'Verdana, Arial',
                    axisLabelPadding: 20,
                },
                legend: {
                    noColumns: 2,
                    show: true,
                    container: '#legendResponseTimesOverTime'
                },
                selection: {
                    mode: 'xy'
                },
                grid: {
                    hoverable: true // IMPORTANT! this is needed for tooltip to
                                    // work
                },
                tooltip: true,
                tooltipOpts: {
                    content: "%s : at %x Average response time was %y ms"
                }
            };
        },
        createGraph: function() {
            var data = this.data;
            var dataset = prepareData(data.result.series, $("#choicesResponseTimesOverTime"));
            var options = this.getOptions();
            prepareOptions(options, data);
            $.plot($("#flotResponseTimesOverTime"), dataset, options);
            // setup overview
            $.plot($("#overviewResponseTimesOverTime"), dataset, prepareOverviewOptions(options));
        }
};

// Response Times Over Time
function refreshResponseTimeOverTime(fixTimestamps) {
    var infos = responseTimesOverTimeInfos;
    prepareSeries(infos.data);
    if(infos.data.result.series.length == 0) {
        setEmptyGraph("#bodyResponseTimeOverTime");
        return;
    }
    if(fixTimestamps) {
        fixTimeStamps(infos.data.result.series, 25200000);
    }
    if(isGraph($("#flotResponseTimesOverTime"))){
        infos.createGraph();
    }else{
        var choiceContainer = $("#choicesResponseTimesOverTime");
        createLegend(choiceContainer, infos);
        infos.createGraph();
        setGraphZoomable("#flotResponseTimesOverTime", "#overviewResponseTimesOverTime");
        $('#footerResponseTimesOverTime .legendColorBox > div').each(function(i){
            $(this).clone().prependTo(choiceContainer.find("li").eq(i));
        });
    }
};

var latenciesOverTimeInfos = {
        data: {"result": {"minY": 299.46721311475414, "minX": 1.79595342E12, "maxY": 714.8941825476428, "series": [{"data": [[1.79595354E12, 299.46721311475414], [1.79595402E12, 513.4072892938501], [1.79595342E12, 304.06224066390075], [1.7959536E12, 356.85245901639337], [1.79595408E12, 714.8941825476428], [1.79595348E12, 318.24601995330084], [1.79595396E12, 465.0327868852461], [1.79595366E12, 305.3939513998935]], "isOverall": false, "label": "Stress Test API Persediaan Request", "isController": false}], "supportsControllersDiscrimination": true, "granularity": 60000, "maxX": 1.79595408E12, "title": "Latencies Over Time"}},
        getOptions: function() {
            return {
                series: {
                    lines: {
                        show: true
                    },
                    points: {
                        show: true
                    }
                },
                xaxis: {
                    mode: "time",
                    timeformat: getTimeFormat(this.data.result.granularity),
                    axisLabel: getElapsedTimeLabel(this.data.result.granularity),
                    axisLabelUseCanvas: true,
                    axisLabelFontSizePixels: 12,
                    axisLabelFontFamily: 'Verdana, Arial',
                    axisLabelPadding: 20,
                },
                yaxis: {
                    axisLabel: "Average response latencies in ms",
                    axisLabelUseCanvas: true,
                    axisLabelFontSizePixels: 12,
                    axisLabelFontFamily: 'Verdana, Arial',
                    axisLabelPadding: 20,
                },
                legend: {
                    noColumns: 2,
                    show: true,
                    container: '#legendLatenciesOverTime'
                },
                selection: {
                    mode: 'xy'
                },
                grid: {
                    hoverable: true // IMPORTANT! this is needed for tooltip to
                                    // work
                },
                tooltip: true,
                tooltipOpts: {
                    content: "%s : at %x Average latency was %y ms"
                }
            };
        },
        createGraph: function () {
            var data = this.data;
            var dataset = prepareData(data.result.series, $("#choicesLatenciesOverTime"));
            var options = this.getOptions();
            prepareOptions(options, data);
            $.plot($("#flotLatenciesOverTime"), dataset, options);
            // setup overview
            $.plot($("#overviewLatenciesOverTime"), dataset, prepareOverviewOptions(options));
        }
};

// Latencies Over Time
function refreshLatenciesOverTime(fixTimestamps) {
    var infos = latenciesOverTimeInfos;
    prepareSeries(infos.data);
    if(infos.data.result.series.length == 0) {
        setEmptyGraph("#bodyLatenciesOverTime");
        return;
    }
    if(fixTimestamps) {
        fixTimeStamps(infos.data.result.series, 25200000);
    }
    if(isGraph($("#flotLatenciesOverTime"))) {
        infos.createGraph();
    }else {
        var choiceContainer = $("#choicesLatenciesOverTime");
        createLegend(choiceContainer, infos);
        infos.createGraph();
        setGraphZoomable("#flotLatenciesOverTime", "#overviewLatenciesOverTime");
        $('#footerLatenciesOverTime .legendColorBox > div').each(function(i){
            $(this).clone().prependTo(choiceContainer.find("li").eq(i));
        });
    }
};

var connectTimeOverTimeInfos = {
        data: {"result": {"minY": 0.17745701549564805, "minX": 1.79595342E12, "maxY": 19.049180327868857, "series": [{"data": [[1.79595354E12, 0.31967213114754106], [1.79595402E12, 4.304328018223238], [1.79595342E12, 1.0093360995850622], [1.7959536E12, 1.1480377545951304], [1.79595408E12, 10.602306920762286], [1.79595348E12, 0.17745701549564805], [1.79595396E12, 19.049180327868857], [1.79595366E12, 0.1848917062863177]], "isOverall": false, "label": "Stress Test API Persediaan Request", "isController": false}], "supportsControllersDiscrimination": true, "granularity": 60000, "maxX": 1.79595408E12, "title": "Connect Time Over Time"}},
        getOptions: function() {
            return {
                series: {
                    lines: {
                        show: true
                    },
                    points: {
                        show: true
                    }
                },
                xaxis: {
                    mode: "time",
                    timeformat: getTimeFormat(this.data.result.granularity),
                    axisLabel: getConnectTimeLabel(this.data.result.granularity),
                    axisLabelUseCanvas: true,
                    axisLabelFontSizePixels: 12,
                    axisLabelFontFamily: 'Verdana, Arial',
                    axisLabelPadding: 20,
                },
                yaxis: {
                    axisLabel: "Average Connect Time in ms",
                    axisLabelUseCanvas: true,
                    axisLabelFontSizePixels: 12,
                    axisLabelFontFamily: 'Verdana, Arial',
                    axisLabelPadding: 20,
                },
                legend: {
                    noColumns: 2,
                    show: true,
                    container: '#legendConnectTimeOverTime'
                },
                selection: {
                    mode: 'xy'
                },
                grid: {
                    hoverable: true // IMPORTANT! this is needed for tooltip to
                                    // work
                },
                tooltip: true,
                tooltipOpts: {
                    content: "%s : at %x Average connect time was %y ms"
                }
            };
        },
        createGraph: function () {
            var data = this.data;
            var dataset = prepareData(data.result.series, $("#choicesConnectTimeOverTime"));
            var options = this.getOptions();
            prepareOptions(options, data);
            $.plot($("#flotConnectTimeOverTime"), dataset, options);
            // setup overview
            $.plot($("#overviewConnectTimeOverTime"), dataset, prepareOverviewOptions(options));
        }
};

// Connect Time Over Time
function refreshConnectTimeOverTime(fixTimestamps) {
    var infos = connectTimeOverTimeInfos;
    prepareSeries(infos.data);
    if(infos.data.result.series.length == 0) {
        setEmptyGraph("#bodyConnectTimeOverTime");
        return;
    }
    if(fixTimestamps) {
        fixTimeStamps(infos.data.result.series, 25200000);
    }
    if(isGraph($("#flotConnectTimeOverTime"))) {
        infos.createGraph();
    }else {
        var choiceContainer = $("#choicesConnectTimeOverTime");
        createLegend(choiceContainer, infos);
        infos.createGraph();
        setGraphZoomable("#flotConnectTimeOverTime", "#overviewConnectTimeOverTime");
        $('#footerConnectTimeOverTime .legendColorBox > div').each(function(i){
            $(this).clone().prependTo(choiceContainer.find("li").eq(i));
        });
    }
};

var responseTimePercentilesOverTimeInfos = {
        data: {"result": {"minY": 251.0, "minX": 1.79595342E12, "maxY": 5191.0, "series": [{"data": [[1.79595354E12, 579.0], [1.79595402E12, 2278.0], [1.79595342E12, 661.0], [1.7959536E12, 5191.0], [1.79595408E12, 5095.0], [1.79595348E12, 4684.0], [1.79595396E12, 1304.0], [1.79595366E12, 864.0]], "isOverall": false, "label": "Max", "isController": false}, {"data": [[1.79595354E12, 264.0], [1.79595402E12, 271.0], [1.79595342E12, 252.0], [1.7959536E12, 260.0], [1.79595408E12, 364.0], [1.79595348E12, 251.0], [1.79595396E12, 315.0], [1.79595366E12, 254.0]], "isOverall": false, "label": "Min", "isController": false}, {"data": [[1.79595354E12, 319.0], [1.79595402E12, 683.0], [1.79595342E12, 326.0], [1.7959536E12, 465.60000000000014], [1.79595408E12, 1017.0], [1.79595348E12, 322.0], [1.79595396E12, 666.2], [1.79595366E12, 335.0]], "isOverall": false, "label": "90th percentile", "isController": false}, {"data": [[1.79595354E12, 526.329999999999], [1.79595402E12, 1812.0900000000001], [1.79595342E12, 595.0], [1.7959536E12, 1301.86], [1.79595408E12, 1525.1499999999999], [1.79595348E12, 991.8800000000001], [1.79595396E12, 1304.0], [1.79595366E12, 539.2699999999995]], "isOverall": false, "label": "99th percentile", "isController": false}, {"data": [[1.79595354E12, 298.0], [1.79595402E12, 456.0], [1.79595342E12, 293.0], [1.7959536E12, 300.0], [1.79595408E12, 645.0], [1.79595348E12, 290.0], [1.79595396E12, 407.0], [1.79595366E12, 296.5]], "isOverall": false, "label": "Median", "isController": false}, {"data": [[1.79595354E12, 339.7499999999999], [1.79595402E12, 814.7999999999993], [1.79595342E12, 349.75], [1.7959536E12, 572.0], [1.79595408E12, 1120.25], [1.79595348E12, 381.39999999999964], [1.79595396E12, 805.8999999999999], [1.79595366E12, 362.34999999999945]], "isOverall": false, "label": "95th percentile", "isController": false}], "supportsControllersDiscrimination": false, "granularity": 60000, "maxX": 1.79595408E12, "title": "Response Time Percentiles Over Time (successful requests only)"}},
        getOptions: function() {
            return {
                series: {
                    lines: {
                        show: true,
                        fill: true
                    },
                    points: {
                        show: true
                    }
                },
                xaxis: {
                    mode: "time",
                    timeformat: getTimeFormat(this.data.result.granularity),
                    axisLabel: getElapsedTimeLabel(this.data.result.granularity),
                    axisLabelUseCanvas: true,
                    axisLabelFontSizePixels: 12,
                    axisLabelFontFamily: 'Verdana, Arial',
                    axisLabelPadding: 20,
                },
                yaxis: {
                    axisLabel: "Response Time in ms",
                    axisLabelUseCanvas: true,
                    axisLabelFontSizePixels: 12,
                    axisLabelFontFamily: 'Verdana, Arial',
                    axisLabelPadding: 20,
                },
                legend: {
                    noColumns: 2,
                    show: true,
                    container: '#legendResponseTimePercentilesOverTime'
                },
                selection: {
                    mode: 'xy'
                },
                grid: {
                    hoverable: true // IMPORTANT! this is needed for tooltip to
                                    // work
                },
                tooltip: true,
                tooltipOpts: {
                    content: "%s : at %x Response time was %y ms"
                }
            };
        },
        createGraph: function () {
            var data = this.data;
            var dataset = prepareData(data.result.series, $("#choicesResponseTimePercentilesOverTime"));
            var options = this.getOptions();
            prepareOptions(options, data);
            $.plot($("#flotResponseTimePercentilesOverTime"), dataset, options);
            // setup overview
            $.plot($("#overviewResponseTimePercentilesOverTime"), dataset, prepareOverviewOptions(options));
        }
};

// Response Time Percentiles Over Time
function refreshResponseTimePercentilesOverTime(fixTimestamps) {
    var infos = responseTimePercentilesOverTimeInfos;
    prepareSeries(infos.data);
    if(fixTimestamps) {
        fixTimeStamps(infos.data.result.series, 25200000);
    }
    if(isGraph($("#flotResponseTimePercentilesOverTime"))) {
        infos.createGraph();
    }else {
        var choiceContainer = $("#choicesResponseTimePercentilesOverTime");
        createLegend(choiceContainer, infos);
        infos.createGraph();
        setGraphZoomable("#flotResponseTimePercentilesOverTime", "#overviewResponseTimePercentilesOverTime");
        $('#footerResponseTimePercentilesOverTime .legendColorBox > div').each(function(i){
            $(this).clone().prependTo(choiceContainer.find("li").eq(i));
        });
    }
};


var responseTimeVsRequestInfos = {
    data: {"result": {"minY": 279.5, "minX": 1.0, "maxY": 1396.0, "series": [{"data": [[2.0, 1346.0], [3.0, 288.0], [4.0, 318.0], [5.0, 357.0], [7.0, 417.0], [8.0, 426.0], [9.0, 290.0], [10.0, 279.5], [11.0, 399.0], [12.0, 530.5], [13.0, 912.5], [14.0, 380.5], [15.0, 428.5], [16.0, 290.0], [17.0, 439.0], [18.0, 451.0], [21.0, 513.0], [22.0, 287.5], [23.0, 291.5], [24.0, 500.0], [25.0, 343.0], [26.0, 286.5], [29.0, 320.0], [30.0, 704.0], [31.0, 1396.0], [32.0, 969.5], [33.0, 348.0], [35.0, 304.0], [34.0, 303.5], [37.0, 297.0], [36.0, 316.0], [40.0, 715.5], [41.0, 354.0], [42.0, 749.5], [44.0, 391.0], [45.0, 351.0], [47.0, 374.0], [46.0, 314.0], [48.0, 725.0], [50.0, 370.0], [51.0, 525.5], [55.0, 391.0], [54.0, 662.0], [56.0, 289.5], [57.0, 482.0], [58.0, 602.5], [59.0, 439.0], [60.0, 350.0], [63.0, 414.0], [62.0, 330.5], [65.0, 285.0], [67.0, 287.0], [64.0, 308.5], [70.0, 320.0], [71.0, 399.0], [69.0, 288.0], [73.0, 423.0], [75.0, 389.5], [74.0, 308.5], [79.0, 320.0], [78.0, 293.0], [77.0, 409.0], [82.0, 288.0], [83.0, 298.0], [80.0, 303.0], [81.0, 294.0], [84.0, 290.0], [85.0, 293.0], [87.0, 288.0], [86.0, 288.5], [89.0, 300.0], [90.0, 288.0], [91.0, 288.0], [88.0, 298.0], [92.0, 290.0], [94.0, 430.0], [98.0, 423.0], [97.0, 526.0], [100.0, 551.5], [106.0, 451.0], [105.0, 802.0], [111.0, 289.0], [109.0, 293.0], [108.0, 585.0], [113.0, 410.0], [115.0, 444.5], [114.0, 506.0], [117.0, 304.0], [119.0, 454.0], [121.0, 424.0], [123.0, 557.0], [126.0, 293.0], [127.0, 405.0], [125.0, 422.0], [124.0, 495.5], [128.0, 294.0], [131.0, 294.0], [130.0, 708.0], [141.0, 289.0], [143.0, 295.0], [142.0, 339.0], [138.0, 625.5], [139.0, 757.0], [145.0, 315.0], [151.0, 307.0], [146.0, 373.5], [148.0, 436.5], [150.0, 499.0], [144.0, 594.0], [157.0, 300.0], [153.0, 300.0], [159.0, 300.0], [158.0, 302.0], [156.0, 386.0], [163.0, 293.0], [161.0, 295.0], [162.0, 300.5], [160.0, 298.5], [166.0, 296.0], [164.0, 297.0], [167.0, 298.5], [173.0, 293.0], [171.0, 289.0], [174.0, 293.0], [172.0, 292.0], [177.0, 292.0], [179.0, 300.0], [176.0, 300.0], [1.0, 1286.5]], "isOverall": false, "label": "Successes", "isController": false}], "supportsControllersDiscrimination": false, "granularity": 1000, "maxX": 179.0, "title": "Response Time Vs Request"}},
    getOptions: function() {
        return {
            series: {
                lines: {
                    show: false
                },
                points: {
                    show: true
                }
            },
            xaxis: {
                axisLabel: "Global number of requests per second",
                axisLabelUseCanvas: true,
                axisLabelFontSizePixels: 12,
                axisLabelFontFamily: 'Verdana, Arial',
                axisLabelPadding: 20,
            },
            yaxis: {
                axisLabel: "Median Response Time in ms",
                axisLabelUseCanvas: true,
                axisLabelFontSizePixels: 12,
                axisLabelFontFamily: 'Verdana, Arial',
                axisLabelPadding: 20,
            },
            legend: {
                noColumns: 2,
                show: true,
                container: '#legendResponseTimeVsRequest'
            },
            selection: {
                mode: 'xy'
            },
            grid: {
                hoverable: true // IMPORTANT! this is needed for tooltip to work
            },
            tooltip: true,
            tooltipOpts: {
                content: "%s : Median response time at %x req/s was %y ms"
            },
            colors: ["#9ACD32", "#FF6347"]
        };
    },
    createGraph: function () {
        var data = this.data;
        var dataset = prepareData(data.result.series, $("#choicesResponseTimeVsRequest"));
        var options = this.getOptions();
        prepareOptions(options, data);
        $.plot($("#flotResponseTimeVsRequest"), dataset, options);
        // setup overview
        $.plot($("#overviewResponseTimeVsRequest"), dataset, prepareOverviewOptions(options));

    }
};

// Response Time vs Request
function refreshResponseTimeVsRequest() {
    var infos = responseTimeVsRequestInfos;
    prepareSeries(infos.data);
    if (isGraph($("#flotResponseTimeVsRequest"))){
        infos.createGraph();
    }else{
        var choiceContainer = $("#choicesResponseTimeVsRequest");
        createLegend(choiceContainer, infos);
        infos.createGraph();
        setGraphZoomable("#flotResponseTimeVsRequest", "#overviewResponseTimeVsRequest");
        $('#footerResponseRimeVsRequest .legendColorBox > div').each(function(i){
            $(this).clone().prependTo(choiceContainer.find("li").eq(i));
        });
    }
};


var latenciesVsRequestInfos = {
    data: {"result": {"minY": 279.5, "minX": 1.0, "maxY": 1396.0, "series": [{"data": [[2.0, 1346.0], [3.0, 288.0], [4.0, 318.0], [5.0, 357.0], [7.0, 417.0], [8.0, 426.0], [9.0, 290.0], [10.0, 279.5], [11.0, 399.0], [12.0, 530.5], [13.0, 912.5], [14.0, 380.5], [15.0, 428.5], [16.0, 290.0], [17.0, 439.0], [18.0, 451.0], [21.0, 513.0], [22.0, 287.5], [23.0, 291.5], [24.0, 500.0], [25.0, 343.0], [26.0, 286.5], [29.0, 320.0], [30.0, 704.0], [31.0, 1396.0], [32.0, 969.5], [33.0, 348.0], [35.0, 304.0], [34.0, 303.5], [37.0, 297.0], [36.0, 316.0], [40.0, 715.5], [41.0, 354.0], [42.0, 749.5], [44.0, 391.0], [45.0, 351.0], [47.0, 374.0], [46.0, 314.0], [48.0, 725.0], [50.0, 370.0], [51.0, 525.5], [55.0, 391.0], [54.0, 662.0], [56.0, 289.5], [57.0, 482.0], [58.0, 602.5], [59.0, 439.0], [60.0, 350.0], [63.0, 414.0], [62.0, 330.5], [65.0, 285.0], [67.0, 287.0], [64.0, 308.5], [70.0, 320.0], [71.0, 399.0], [69.0, 288.0], [73.0, 423.0], [75.0, 389.5], [74.0, 308.5], [79.0, 320.0], [78.0, 293.0], [77.0, 409.0], [82.0, 288.0], [83.0, 298.0], [80.0, 303.0], [81.0, 294.0], [84.0, 290.0], [85.0, 293.0], [87.0, 288.0], [86.0, 288.5], [89.0, 300.0], [90.0, 288.0], [91.0, 288.0], [88.0, 298.0], [92.0, 290.0], [94.0, 430.0], [98.0, 423.0], [97.0, 526.0], [100.0, 551.5], [106.0, 451.0], [105.0, 802.0], [111.0, 289.0], [109.0, 293.0], [108.0, 585.0], [113.0, 410.0], [115.0, 444.5], [114.0, 506.0], [117.0, 304.0], [119.0, 454.0], [121.0, 424.0], [123.0, 557.0], [126.0, 293.0], [127.0, 405.0], [125.0, 422.0], [124.0, 495.5], [128.0, 294.0], [131.0, 294.0], [130.0, 708.0], [141.0, 289.0], [143.0, 295.0], [142.0, 339.0], [138.0, 625.5], [139.0, 757.0], [145.0, 315.0], [151.0, 307.0], [146.0, 373.5], [148.0, 436.5], [150.0, 499.0], [144.0, 594.0], [157.0, 300.0], [153.0, 300.0], [159.0, 300.0], [158.0, 302.0], [156.0, 386.0], [163.0, 293.0], [161.0, 295.0], [162.0, 300.5], [160.0, 298.5], [166.0, 296.0], [164.0, 297.0], [167.0, 298.5], [173.0, 293.0], [171.0, 289.0], [174.0, 293.0], [172.0, 292.0], [177.0, 292.0], [179.0, 300.0], [176.0, 300.0], [1.0, 1286.5]], "isOverall": false, "label": "Successes", "isController": false}], "supportsControllersDiscrimination": false, "granularity": 1000, "maxX": 179.0, "title": "Latencies Vs Request"}},
    getOptions: function() {
        return{
            series: {
                lines: {
                    show: false
                },
                points: {
                    show: true
                }
            },
            xaxis: {
                axisLabel: "Global number of requests per second",
                axisLabelUseCanvas: true,
                axisLabelFontSizePixels: 12,
                axisLabelFontFamily: 'Verdana, Arial',
                axisLabelPadding: 20,
            },
            yaxis: {
                axisLabel: "Median Latency in ms",
                axisLabelUseCanvas: true,
                axisLabelFontSizePixels: 12,
                axisLabelFontFamily: 'Verdana, Arial',
                axisLabelPadding: 20,
            },
            legend: { noColumns: 2,show: true, container: '#legendLatencyVsRequest' },
            selection: {
                mode: 'xy'
            },
            grid: {
                hoverable: true // IMPORTANT! this is needed for tooltip to work
            },
            tooltip: true,
            tooltipOpts: {
                content: "%s : Median Latency time at %x req/s was %y ms"
            },
            colors: ["#9ACD32", "#FF6347"]
        };
    },
    createGraph: function () {
        var data = this.data;
        var dataset = prepareData(data.result.series, $("#choicesLatencyVsRequest"));
        var options = this.getOptions();
        prepareOptions(options, data);
        $.plot($("#flotLatenciesVsRequest"), dataset, options);
        // setup overview
        $.plot($("#overviewLatenciesVsRequest"), dataset, prepareOverviewOptions(options));
    }
};

// Latencies vs Request
function refreshLatenciesVsRequest() {
        var infos = latenciesVsRequestInfos;
        prepareSeries(infos.data);
        if(isGraph($("#flotLatenciesVsRequest"))){
            infos.createGraph();
        }else{
            var choiceContainer = $("#choicesLatencyVsRequest");
            createLegend(choiceContainer, infos);
            infos.createGraph();
            setGraphZoomable("#flotLatenciesVsRequest", "#overviewLatenciesVsRequest");
            $('#footerLatenciesVsRequest .legendColorBox > div').each(function(i){
                $(this).clone().prependTo(choiceContainer.find("li").eq(i));
            });
        }
};

var hitsPerSecondInfos = {
        data: {"result": {"minY": 1.15, "minX": 1.79595342E12, "maxY": 125.56666666666666, "series": [{"data": [[1.79595354E12, 1.6166666666666667], [1.79595402E12, 74.16666666666667], [1.79595342E12, 16.466666666666665], [1.7959536E12, 34.18333333333333], [1.79595408E12, 32.1], [1.79595348E12, 78.53333333333333], [1.79595396E12, 1.15], [1.79595366E12, 125.56666666666666]], "isOverall": false, "label": "hitsPerSecond", "isController": false}], "supportsControllersDiscrimination": false, "granularity": 60000, "maxX": 1.79595408E12, "title": "Hits Per Second"}},
        getOptions: function() {
            return {
                series: {
                    lines: {
                        show: true
                    },
                    points: {
                        show: true
                    }
                },
                xaxis: {
                    mode: "time",
                    timeformat: getTimeFormat(this.data.result.granularity),
                    axisLabel: getElapsedTimeLabel(this.data.result.granularity),
                    axisLabelUseCanvas: true,
                    axisLabelFontSizePixels: 12,
                    axisLabelFontFamily: 'Verdana, Arial',
                    axisLabelPadding: 20,
                },
                yaxis: {
                    axisLabel: "Number of hits / sec",
                    axisLabelUseCanvas: true,
                    axisLabelFontSizePixels: 12,
                    axisLabelFontFamily: 'Verdana, Arial',
                    axisLabelPadding: 20
                },
                legend: {
                    noColumns: 2,
                    show: true,
                    container: "#legendHitsPerSecond"
                },
                selection: {
                    mode : 'xy'
                },
                grid: {
                    hoverable: true // IMPORTANT! this is needed for tooltip to
                                    // work
                },
                tooltip: true,
                tooltipOpts: {
                    content: "%s at %x was %y.2 hits/sec"
                }
            };
        },
        createGraph: function createGraph() {
            var data = this.data;
            var dataset = prepareData(data.result.series, $("#choicesHitsPerSecond"));
            var options = this.getOptions();
            prepareOptions(options, data);
            $.plot($("#flotHitsPerSecond"), dataset, options);
            // setup overview
            $.plot($("#overviewHitsPerSecond"), dataset, prepareOverviewOptions(options));
        }
};

// Hits per second
function refreshHitsPerSecond(fixTimestamps) {
    var infos = hitsPerSecondInfos;
    prepareSeries(infos.data);
    if(fixTimestamps) {
        fixTimeStamps(infos.data.result.series, 25200000);
    }
    if (isGraph($("#flotHitsPerSecond"))){
        infos.createGraph();
    }else{
        var choiceContainer = $("#choicesHitsPerSecond");
        createLegend(choiceContainer, infos);
        infos.createGraph();
        setGraphZoomable("#flotHitsPerSecond", "#overviewHitsPerSecond");
        $('#footerHitsPerSecond .legendColorBox > div').each(function(i){
            $(this).clone().prependTo(choiceContainer.find("li").eq(i));
        });
    }
}

var codesPerSecondInfos = {
        data: {"result": {"minY": 1.0166666666666666, "minX": 1.79595342E12, "maxY": 126.2, "series": [{"data": [[1.79595354E12, 2.033333333333333], [1.79595402E12, 73.16666666666667], [1.79595342E12, 16.066666666666666], [1.7959536E12, 33.55], [1.79595408E12, 33.233333333333334], [1.79595348E12, 78.51666666666667], [1.79595396E12, 1.0166666666666666], [1.79595366E12, 126.2]], "isOverall": false, "label": "200", "isController": false}], "supportsControllersDiscrimination": false, "granularity": 60000, "maxX": 1.79595408E12, "title": "Codes Per Second"}},
        getOptions: function(){
            return {
                series: {
                    lines: {
                        show: true
                    },
                    points: {
                        show: true
                    }
                },
                xaxis: {
                    mode: "time",
                    timeformat: getTimeFormat(this.data.result.granularity),
                    axisLabel: getElapsedTimeLabel(this.data.result.granularity),
                    axisLabelUseCanvas: true,
                    axisLabelFontSizePixels: 12,
                    axisLabelFontFamily: 'Verdana, Arial',
                    axisLabelPadding: 20,
                },
                yaxis: {
                    axisLabel: "Number of responses / sec",
                    axisLabelUseCanvas: true,
                    axisLabelFontSizePixels: 12,
                    axisLabelFontFamily: 'Verdana, Arial',
                    axisLabelPadding: 20,
                },
                legend: {
                    noColumns: 2,
                    show: true,
                    container: "#legendCodesPerSecond"
                },
                selection: {
                    mode: 'xy'
                },
                grid: {
                    hoverable: true // IMPORTANT! this is needed for tooltip to
                                    // work
                },
                tooltip: true,
                tooltipOpts: {
                    content: "Number of Response Codes %s at %x was %y.2 responses / sec"
                }
            };
        },
    createGraph: function() {
        var data = this.data;
        var dataset = prepareData(data.result.series, $("#choicesCodesPerSecond"));
        var options = this.getOptions();
        prepareOptions(options, data);
        $.plot($("#flotCodesPerSecond"), dataset, options);
        // setup overview
        $.plot($("#overviewCodesPerSecond"), dataset, prepareOverviewOptions(options));
    }
};

// Codes per second
function refreshCodesPerSecond(fixTimestamps) {
    var infos = codesPerSecondInfos;
    prepareSeries(infos.data);
    if(fixTimestamps) {
        fixTimeStamps(infos.data.result.series, 25200000);
    }
    if(isGraph($("#flotCodesPerSecond"))){
        infos.createGraph();
    }else{
        var choiceContainer = $("#choicesCodesPerSecond");
        createLegend(choiceContainer, infos);
        infos.createGraph();
        setGraphZoomable("#flotCodesPerSecond", "#overviewCodesPerSecond");
        $('#footerCodesPerSecond .legendColorBox > div').each(function(i){
            $(this).clone().prependTo(choiceContainer.find("li").eq(i));
        });
    }
};

var transactionsPerSecondInfos = {
        data: {"result": {"minY": 1.0166666666666666, "minX": 1.79595342E12, "maxY": 126.2, "series": [{"data": [[1.79595354E12, 2.033333333333333], [1.79595402E12, 73.16666666666667], [1.79595342E12, 16.066666666666666], [1.7959536E12, 33.55], [1.79595408E12, 33.233333333333334], [1.79595348E12, 78.51666666666667], [1.79595396E12, 1.0166666666666666], [1.79595366E12, 126.2]], "isOverall": false, "label": "Stress Test API Persediaan Request-success", "isController": false}], "supportsControllersDiscrimination": true, "granularity": 60000, "maxX": 1.79595408E12, "title": "Transactions Per Second"}},
        getOptions: function(){
            return {
                series: {
                    lines: {
                        show: true
                    },
                    points: {
                        show: true
                    }
                },
                xaxis: {
                    mode: "time",
                    timeformat: getTimeFormat(this.data.result.granularity),
                    axisLabel: getElapsedTimeLabel(this.data.result.granularity),
                    axisLabelUseCanvas: true,
                    axisLabelFontSizePixels: 12,
                    axisLabelFontFamily: 'Verdana, Arial',
                    axisLabelPadding: 20,
                },
                yaxis: {
                    axisLabel: "Number of transactions / sec",
                    axisLabelUseCanvas: true,
                    axisLabelFontSizePixels: 12,
                    axisLabelFontFamily: 'Verdana, Arial',
                    axisLabelPadding: 20
                },
                legend: {
                    noColumns: 2,
                    show: true,
                    container: "#legendTransactionsPerSecond"
                },
                selection: {
                    mode: 'xy'
                },
                grid: {
                    hoverable: true // IMPORTANT! this is needed for tooltip to
                                    // work
                },
                tooltip: true,
                tooltipOpts: {
                    content: "%s at %x was %y transactions / sec"
                }
            };
        },
    createGraph: function () {
        var data = this.data;
        var dataset = prepareData(data.result.series, $("#choicesTransactionsPerSecond"));
        var options = this.getOptions();
        prepareOptions(options, data);
        $.plot($("#flotTransactionsPerSecond"), dataset, options);
        // setup overview
        $.plot($("#overviewTransactionsPerSecond"), dataset, prepareOverviewOptions(options));
    }
};

// Transactions per second
function refreshTransactionsPerSecond(fixTimestamps) {
    var infos = transactionsPerSecondInfos;
    prepareSeries(infos.data);
    if(infos.data.result.series.length == 0) {
        setEmptyGraph("#bodyTransactionsPerSecond");
        return;
    }
    if(fixTimestamps) {
        fixTimeStamps(infos.data.result.series, 25200000);
    }
    if(isGraph($("#flotTransactionsPerSecond"))){
        infos.createGraph();
    }else{
        var choiceContainer = $("#choicesTransactionsPerSecond");
        createLegend(choiceContainer, infos);
        infos.createGraph();
        setGraphZoomable("#flotTransactionsPerSecond", "#overviewTransactionsPerSecond");
        $('#footerTransactionsPerSecond .legendColorBox > div').each(function(i){
            $(this).clone().prependTo(choiceContainer.find("li").eq(i));
        });
    }
};

var totalTPSInfos = {
        data: {"result": {"minY": 1.0166666666666666, "minX": 1.79595342E12, "maxY": 126.2, "series": [{"data": [[1.79595354E12, 2.033333333333333], [1.79595402E12, 73.16666666666667], [1.79595342E12, 16.066666666666666], [1.7959536E12, 33.55], [1.79595408E12, 33.233333333333334], [1.79595348E12, 78.51666666666667], [1.79595396E12, 1.0166666666666666], [1.79595366E12, 126.2]], "isOverall": false, "label": "Transaction-success", "isController": false}, {"data": [], "isOverall": false, "label": "Transaction-failure", "isController": false}], "supportsControllersDiscrimination": true, "granularity": 60000, "maxX": 1.79595408E12, "title": "Total Transactions Per Second"}},
        getOptions: function(){
            return {
                series: {
                    lines: {
                        show: true
                    },
                    points: {
                        show: true
                    }
                },
                xaxis: {
                    mode: "time",
                    timeformat: getTimeFormat(this.data.result.granularity),
                    axisLabel: getElapsedTimeLabel(this.data.result.granularity),
                    axisLabelUseCanvas: true,
                    axisLabelFontSizePixels: 12,
                    axisLabelFontFamily: 'Verdana, Arial',
                    axisLabelPadding: 20,
                },
                yaxis: {
                    axisLabel: "Number of transactions / sec",
                    axisLabelUseCanvas: true,
                    axisLabelFontSizePixels: 12,
                    axisLabelFontFamily: 'Verdana, Arial',
                    axisLabelPadding: 20
                },
                legend: {
                    noColumns: 2,
                    show: true,
                    container: "#legendTotalTPS"
                },
                selection: {
                    mode: 'xy'
                },
                grid: {
                    hoverable: true // IMPORTANT! this is needed for tooltip to
                                    // work
                },
                tooltip: true,
                tooltipOpts: {
                    content: "%s at %x was %y transactions / sec"
                },
                colors: ["#9ACD32", "#FF6347"]
            };
        },
    createGraph: function () {
        var data = this.data;
        var dataset = prepareData(data.result.series, $("#choicesTotalTPS"));
        var options = this.getOptions();
        prepareOptions(options, data);
        $.plot($("#flotTotalTPS"), dataset, options);
        // setup overview
        $.plot($("#overviewTotalTPS"), dataset, prepareOverviewOptions(options));
    }
};

// Total Transactions per second
function refreshTotalTPS(fixTimestamps) {
    var infos = totalTPSInfos;
    // We want to ignore seriesFilter
    prepareSeries(infos.data, false, true);
    if(fixTimestamps) {
        fixTimeStamps(infos.data.result.series, 25200000);
    }
    if(isGraph($("#flotTotalTPS"))){
        infos.createGraph();
    }else{
        var choiceContainer = $("#choicesTotalTPS");
        createLegend(choiceContainer, infos);
        infos.createGraph();
        setGraphZoomable("#flotTotalTPS", "#overviewTotalTPS");
        $('#footerTotalTPS .legendColorBox > div').each(function(i){
            $(this).clone().prependTo(choiceContainer.find("li").eq(i));
        });
    }
};

// Collapse the graph matching the specified DOM element depending the collapsed
// status
function collapse(elem, collapsed){
    if(collapsed){
        $(elem).parent().find(".fa-chevron-up").removeClass("fa-chevron-up").addClass("fa-chevron-down");
    } else {
        $(elem).parent().find(".fa-chevron-down").removeClass("fa-chevron-down").addClass("fa-chevron-up");
        if (elem.id == "bodyBytesThroughputOverTime") {
            if (isGraph($(elem).find('.flot-chart-content')) == false) {
                refreshBytesThroughputOverTime(true);
            }
            document.location.href="#bytesThroughputOverTime";
        } else if (elem.id == "bodyLatenciesOverTime") {
            if (isGraph($(elem).find('.flot-chart-content')) == false) {
                refreshLatenciesOverTime(true);
            }
            document.location.href="#latenciesOverTime";
        } else if (elem.id == "bodyCustomGraph") {
            if (isGraph($(elem).find('.flot-chart-content')) == false) {
                refreshCustomGraph(true);
            }
            document.location.href="#responseCustomGraph";
        } else if (elem.id == "bodyConnectTimeOverTime") {
            if (isGraph($(elem).find('.flot-chart-content')) == false) {
                refreshConnectTimeOverTime(true);
            }
            document.location.href="#connectTimeOverTime";
        } else if (elem.id == "bodyResponseTimePercentilesOverTime") {
            if (isGraph($(elem).find('.flot-chart-content')) == false) {
                refreshResponseTimePercentilesOverTime(true);
            }
            document.location.href="#responseTimePercentilesOverTime";
        } else if (elem.id == "bodyResponseTimeDistribution") {
            if (isGraph($(elem).find('.flot-chart-content')) == false) {
                refreshResponseTimeDistribution();
            }
            document.location.href="#responseTimeDistribution" ;
        } else if (elem.id == "bodySyntheticResponseTimeDistribution") {
            if (isGraph($(elem).find('.flot-chart-content')) == false) {
                refreshSyntheticResponseTimeDistribution();
            }
            document.location.href="#syntheticResponseTimeDistribution" ;
        } else if (elem.id == "bodyActiveThreadsOverTime") {
            if (isGraph($(elem).find('.flot-chart-content')) == false) {
                refreshActiveThreadsOverTime(true);
            }
            document.location.href="#activeThreadsOverTime";
        } else if (elem.id == "bodyTimeVsThreads") {
            if (isGraph($(elem).find('.flot-chart-content')) == false) {
                refreshTimeVsThreads();
            }
            document.location.href="#timeVsThreads" ;
        } else if (elem.id == "bodyCodesPerSecond") {
            if (isGraph($(elem).find('.flot-chart-content')) == false) {
                refreshCodesPerSecond(true);
            }
            document.location.href="#codesPerSecond";
        } else if (elem.id == "bodyTransactionsPerSecond") {
            if (isGraph($(elem).find('.flot-chart-content')) == false) {
                refreshTransactionsPerSecond(true);
            }
            document.location.href="#transactionsPerSecond";
        } else if (elem.id == "bodyTotalTPS") {
            if (isGraph($(elem).find('.flot-chart-content')) == false) {
                refreshTotalTPS(true);
            }
            document.location.href="#totalTPS";
        } else if (elem.id == "bodyResponseTimeVsRequest") {
            if (isGraph($(elem).find('.flot-chart-content')) == false) {
                refreshResponseTimeVsRequest();
            }
            document.location.href="#responseTimeVsRequest";
        } else if (elem.id == "bodyLatenciesVsRequest") {
            if (isGraph($(elem).find('.flot-chart-content')) == false) {
                refreshLatenciesVsRequest();
            }
            document.location.href="#latencyVsRequest";
        }
    }
}

/*
 * Activates or deactivates all series of the specified graph (represented by id parameter)
 * depending on checked argument.
 */
function toggleAll(id, checked){
    var placeholder = document.getElementById(id);

    var cases = $(placeholder).find(':checkbox');
    cases.prop('checked', checked);
    $(cases).parent().children().children().toggleClass("legend-disabled", !checked);

    var choiceContainer;
    if ( id == "choicesBytesThroughputOverTime"){
        choiceContainer = $("#choicesBytesThroughputOverTime");
        refreshBytesThroughputOverTime(false);
    } else if(id == "choicesResponseTimesOverTime"){
        choiceContainer = $("#choicesResponseTimesOverTime");
        refreshResponseTimeOverTime(false);
    }else if(id == "choicesResponseCustomGraph"){
        choiceContainer = $("#choicesResponseCustomGraph");
        refreshCustomGraph(false);
    } else if ( id == "choicesLatenciesOverTime"){
        choiceContainer = $("#choicesLatenciesOverTime");
        refreshLatenciesOverTime(false);
    } else if ( id == "choicesConnectTimeOverTime"){
        choiceContainer = $("#choicesConnectTimeOverTime");
        refreshConnectTimeOverTime(false);
    } else if ( id == "choicesResponseTimePercentilesOverTime"){
        choiceContainer = $("#choicesResponseTimePercentilesOverTime");
        refreshResponseTimePercentilesOverTime(false);
    } else if ( id == "choicesResponseTimePercentiles"){
        choiceContainer = $("#choicesResponseTimePercentiles");
        refreshResponseTimePercentiles();
    } else if(id == "choicesActiveThreadsOverTime"){
        choiceContainer = $("#choicesActiveThreadsOverTime");
        refreshActiveThreadsOverTime(false);
    } else if ( id == "choicesTimeVsThreads"){
        choiceContainer = $("#choicesTimeVsThreads");
        refreshTimeVsThreads();
    } else if ( id == "choicesSyntheticResponseTimeDistribution"){
        choiceContainer = $("#choicesSyntheticResponseTimeDistribution");
        refreshSyntheticResponseTimeDistribution();
    } else if ( id == "choicesResponseTimeDistribution"){
        choiceContainer = $("#choicesResponseTimeDistribution");
        refreshResponseTimeDistribution();
    } else if ( id == "choicesHitsPerSecond"){
        choiceContainer = $("#choicesHitsPerSecond");
        refreshHitsPerSecond(false);
    } else if(id == "choicesCodesPerSecond"){
        choiceContainer = $("#choicesCodesPerSecond");
        refreshCodesPerSecond(false);
    } else if ( id == "choicesTransactionsPerSecond"){
        choiceContainer = $("#choicesTransactionsPerSecond");
        refreshTransactionsPerSecond(false);
    } else if ( id == "choicesTotalTPS"){
        choiceContainer = $("#choicesTotalTPS");
        refreshTotalTPS(false);
    } else if ( id == "choicesResponseTimeVsRequest"){
        choiceContainer = $("#choicesResponseTimeVsRequest");
        refreshResponseTimeVsRequest();
    } else if ( id == "choicesLatencyVsRequest"){
        choiceContainer = $("#choicesLatencyVsRequest");
        refreshLatenciesVsRequest();
    }
    var color = checked ? "black" : "#818181";
    if(choiceContainer != null) {
        choiceContainer.find("label").each(function(){
            this.style.color = color;
        });
    }
}

