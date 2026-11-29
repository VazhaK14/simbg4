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
        data: {"result": {"minY": 271.0, "minX": 0.0, "maxY": 5095.0, "series": [{"data": [[0.0, 271.0], [0.1, 305.0], [0.2, 315.0], [0.3, 321.0], [0.4, 323.0], [0.5, 324.0], [0.6, 325.0], [0.7, 328.0], [0.8, 328.0], [0.9, 329.0], [1.0, 331.0], [1.1, 332.0], [1.2, 332.0], [1.3, 333.0], [1.4, 335.0], [1.5, 335.0], [1.6, 336.0], [1.7, 337.0], [1.8, 338.0], [1.9, 339.0], [2.0, 340.0], [2.1, 340.0], [2.2, 341.0], [2.3, 341.0], [2.4, 342.0], [2.5, 343.0], [2.6, 344.0], [2.7, 345.0], [2.8, 345.0], [2.9, 346.0], [3.0, 346.0], [3.1, 347.0], [3.2, 347.0], [3.3, 348.0], [3.4, 349.0], [3.5, 349.0], [3.6, 350.0], [3.7, 350.0], [3.8, 351.0], [3.9, 352.0], [4.0, 352.0], [4.1, 353.0], [4.2, 353.0], [4.3, 354.0], [4.4, 354.0], [4.5, 354.0], [4.6, 355.0], [4.7, 356.0], [4.8, 357.0], [4.9, 357.0], [5.0, 358.0], [5.1, 358.0], [5.2, 359.0], [5.3, 359.0], [5.4, 360.0], [5.5, 360.0], [5.6, 361.0], [5.7, 362.0], [5.8, 363.0], [5.9, 363.0], [6.0, 363.0], [6.1, 363.0], [6.2, 364.0], [6.3, 364.0], [6.4, 364.0], [6.5, 365.0], [6.6, 366.0], [6.7, 366.0], [6.8, 367.0], [6.9, 368.0], [7.0, 368.0], [7.1, 368.0], [7.2, 369.0], [7.3, 369.0], [7.4, 370.0], [7.5, 370.0], [7.6, 370.0], [7.7, 371.0], [7.8, 371.0], [7.9, 371.0], [8.0, 372.0], [8.1, 372.0], [8.2, 372.0], [8.3, 373.0], [8.4, 374.0], [8.5, 374.0], [8.6, 374.0], [8.7, 374.0], [8.8, 375.0], [8.9, 375.0], [9.0, 375.0], [9.1, 376.0], [9.2, 376.0], [9.3, 376.0], [9.4, 377.0], [9.5, 377.0], [9.6, 377.0], [9.7, 378.0], [9.8, 378.0], [9.9, 379.0], [10.0, 379.0], [10.1, 380.0], [10.2, 381.0], [10.3, 381.0], [10.4, 381.0], [10.5, 381.0], [10.6, 382.0], [10.7, 382.0], [10.8, 382.0], [10.9, 383.0], [11.0, 383.0], [11.1, 383.0], [11.2, 384.0], [11.3, 384.0], [11.4, 385.0], [11.5, 385.0], [11.6, 385.0], [11.7, 386.0], [11.8, 386.0], [11.9, 386.0], [12.0, 386.0], [12.1, 387.0], [12.2, 387.0], [12.3, 388.0], [12.4, 388.0], [12.5, 388.0], [12.6, 389.0], [12.7, 389.0], [12.8, 389.0], [12.9, 390.0], [13.0, 390.0], [13.1, 390.0], [13.2, 391.0], [13.3, 391.0], [13.4, 391.0], [13.5, 391.0], [13.6, 391.0], [13.7, 392.0], [13.8, 392.0], [13.9, 392.0], [14.0, 393.0], [14.1, 393.0], [14.2, 393.0], [14.3, 394.0], [14.4, 394.0], [14.5, 394.0], [14.6, 394.0], [14.7, 394.0], [14.8, 395.0], [14.9, 395.0], [15.0, 395.0], [15.1, 395.0], [15.2, 395.0], [15.3, 396.0], [15.4, 396.0], [15.5, 396.0], [15.6, 396.0], [15.7, 396.0], [15.8, 397.0], [15.9, 397.0], [16.0, 398.0], [16.1, 398.0], [16.2, 398.0], [16.3, 399.0], [16.4, 399.0], [16.5, 399.0], [16.6, 399.0], [16.7, 400.0], [16.8, 400.0], [16.9, 400.0], [17.0, 400.0], [17.1, 401.0], [17.2, 401.0], [17.3, 401.0], [17.4, 402.0], [17.5, 402.0], [17.6, 402.0], [17.7, 402.0], [17.8, 403.0], [17.9, 403.0], [18.0, 403.0], [18.1, 403.0], [18.2, 404.0], [18.3, 404.0], [18.4, 404.0], [18.5, 405.0], [18.6, 405.0], [18.7, 405.0], [18.8, 405.0], [18.9, 406.0], [19.0, 406.0], [19.1, 406.0], [19.2, 407.0], [19.3, 407.0], [19.4, 407.0], [19.5, 407.0], [19.6, 408.0], [19.7, 408.0], [19.8, 408.0], [19.9, 408.0], [20.0, 409.0], [20.1, 409.0], [20.2, 409.0], [20.3, 409.0], [20.4, 410.0], [20.5, 410.0], [20.6, 410.0], [20.7, 411.0], [20.8, 411.0], [20.9, 411.0], [21.0, 412.0], [21.1, 412.0], [21.2, 412.0], [21.3, 412.0], [21.4, 412.0], [21.5, 412.0], [21.6, 413.0], [21.7, 413.0], [21.8, 413.0], [21.9, 414.0], [22.0, 414.0], [22.1, 414.0], [22.2, 415.0], [22.3, 415.0], [22.4, 415.0], [22.5, 415.0], [22.6, 415.0], [22.7, 416.0], [22.8, 416.0], [22.9, 416.0], [23.0, 417.0], [23.1, 417.0], [23.2, 417.0], [23.3, 417.0], [23.4, 418.0], [23.5, 418.0], [23.6, 418.0], [23.7, 419.0], [23.8, 419.0], [23.9, 419.0], [24.0, 420.0], [24.1, 420.0], [24.2, 420.0], [24.3, 421.0], [24.4, 421.0], [24.5, 422.0], [24.6, 422.0], [24.7, 422.0], [24.8, 422.0], [24.9, 422.0], [25.0, 423.0], [25.1, 423.0], [25.2, 423.0], [25.3, 424.0], [25.4, 424.0], [25.5, 424.0], [25.6, 425.0], [25.7, 425.0], [25.8, 425.0], [25.9, 426.0], [26.0, 426.0], [26.1, 426.0], [26.2, 426.0], [26.3, 427.0], [26.4, 427.0], [26.5, 427.0], [26.6, 428.0], [26.7, 428.0], [26.8, 428.0], [26.9, 428.0], [27.0, 428.0], [27.1, 429.0], [27.2, 429.0], [27.3, 430.0], [27.4, 430.0], [27.5, 430.0], [27.6, 431.0], [27.7, 431.0], [27.8, 431.0], [27.9, 432.0], [28.0, 432.0], [28.1, 432.0], [28.2, 432.0], [28.3, 433.0], [28.4, 433.0], [28.5, 433.0], [28.6, 434.0], [28.7, 434.0], [28.8, 434.0], [28.9, 435.0], [29.0, 435.0], [29.1, 435.0], [29.2, 435.0], [29.3, 435.0], [29.4, 436.0], [29.5, 436.0], [29.6, 436.0], [29.7, 437.0], [29.8, 437.0], [29.9, 437.0], [30.0, 437.0], [30.1, 438.0], [30.2, 438.0], [30.3, 438.0], [30.4, 438.0], [30.5, 439.0], [30.6, 439.0], [30.7, 439.0], [30.8, 440.0], [30.9, 440.0], [31.0, 440.0], [31.1, 440.0], [31.2, 440.0], [31.3, 440.0], [31.4, 440.0], [31.5, 441.0], [31.6, 441.0], [31.7, 441.0], [31.8, 442.0], [31.9, 442.0], [32.0, 442.0], [32.1, 442.0], [32.2, 443.0], [32.3, 443.0], [32.4, 443.0], [32.5, 443.0], [32.6, 444.0], [32.7, 444.0], [32.8, 445.0], [32.9, 445.0], [33.0, 445.0], [33.1, 446.0], [33.2, 446.0], [33.3, 447.0], [33.4, 447.0], [33.5, 448.0], [33.6, 448.0], [33.7, 448.0], [33.8, 449.0], [33.9, 449.0], [34.0, 449.0], [34.1, 450.0], [34.2, 450.0], [34.3, 450.0], [34.4, 450.0], [34.5, 451.0], [34.6, 451.0], [34.7, 451.0], [34.8, 452.0], [34.9, 452.0], [35.0, 453.0], [35.1, 453.0], [35.2, 453.0], [35.3, 454.0], [35.4, 454.0], [35.5, 454.0], [35.6, 454.0], [35.7, 454.0], [35.8, 455.0], [35.9, 455.0], [36.0, 455.0], [36.1, 456.0], [36.2, 456.0], [36.3, 457.0], [36.4, 457.0], [36.5, 457.0], [36.6, 457.0], [36.7, 458.0], [36.8, 458.0], [36.9, 458.0], [37.0, 459.0], [37.1, 459.0], [37.2, 460.0], [37.3, 460.0], [37.4, 461.0], [37.5, 461.0], [37.6, 461.0], [37.7, 462.0], [37.8, 462.0], [37.9, 462.0], [38.0, 463.0], [38.1, 463.0], [38.2, 464.0], [38.3, 464.0], [38.4, 465.0], [38.5, 465.0], [38.6, 466.0], [38.7, 466.0], [38.8, 466.0], [38.9, 467.0], [39.0, 468.0], [39.1, 468.0], [39.2, 469.0], [39.3, 469.0], [39.4, 470.0], [39.5, 470.0], [39.6, 470.0], [39.7, 470.0], [39.8, 471.0], [39.9, 471.0], [40.0, 471.0], [40.1, 472.0], [40.2, 472.0], [40.3, 473.0], [40.4, 474.0], [40.5, 474.0], [40.6, 475.0], [40.7, 475.0], [40.8, 475.0], [40.9, 476.0], [41.0, 476.0], [41.1, 477.0], [41.2, 477.0], [41.3, 478.0], [41.4, 478.0], [41.5, 479.0], [41.6, 479.0], [41.7, 479.0], [41.8, 480.0], [41.9, 480.0], [42.0, 480.0], [42.1, 481.0], [42.2, 481.0], [42.3, 481.0], [42.4, 481.0], [42.5, 482.0], [42.6, 482.0], [42.7, 482.0], [42.8, 482.0], [42.9, 482.0], [43.0, 482.0], [43.1, 483.0], [43.2, 483.0], [43.3, 483.0], [43.4, 483.0], [43.5, 484.0], [43.6, 484.0], [43.7, 484.0], [43.8, 485.0], [43.9, 485.0], [44.0, 485.0], [44.1, 485.0], [44.2, 486.0], [44.3, 486.0], [44.4, 486.0], [44.5, 486.0], [44.6, 486.0], [44.7, 486.0], [44.8, 487.0], [44.9, 487.0], [45.0, 487.0], [45.1, 487.0], [45.2, 487.0], [45.3, 488.0], [45.4, 488.0], [45.5, 488.0], [45.6, 489.0], [45.7, 489.0], [45.8, 489.0], [45.9, 489.0], [46.0, 490.0], [46.1, 490.0], [46.2, 490.0], [46.3, 491.0], [46.4, 491.0], [46.5, 491.0], [46.6, 491.0], [46.7, 491.0], [46.8, 492.0], [46.9, 492.0], [47.0, 492.0], [47.1, 492.0], [47.2, 493.0], [47.3, 493.0], [47.4, 494.0], [47.5, 494.0], [47.6, 494.0], [47.7, 495.0], [47.8, 496.0], [47.9, 497.0], [48.0, 497.0], [48.1, 497.0], [48.2, 498.0], [48.3, 498.0], [48.4, 499.0], [48.5, 499.0], [48.6, 499.0], [48.7, 499.0], [48.8, 500.0], [48.9, 500.0], [49.0, 500.0], [49.1, 501.0], [49.2, 501.0], [49.3, 502.0], [49.4, 502.0], [49.5, 502.0], [49.6, 503.0], [49.7, 503.0], [49.8, 503.0], [49.9, 504.0], [50.0, 504.0], [50.1, 505.0], [50.2, 505.0], [50.3, 506.0], [50.4, 506.0], [50.5, 506.0], [50.6, 507.0], [50.7, 507.0], [50.8, 508.0], [50.9, 508.0], [51.0, 508.0], [51.1, 509.0], [51.2, 509.0], [51.3, 510.0], [51.4, 510.0], [51.5, 510.0], [51.6, 511.0], [51.7, 512.0], [51.8, 513.0], [51.9, 513.0], [52.0, 513.0], [52.1, 513.0], [52.2, 514.0], [52.3, 514.0], [52.4, 515.0], [52.5, 515.0], [52.6, 515.0], [52.7, 515.0], [52.8, 516.0], [52.9, 516.0], [53.0, 517.0], [53.1, 517.0], [53.2, 518.0], [53.3, 518.0], [53.4, 519.0], [53.5, 519.0], [53.6, 519.0], [53.7, 519.0], [53.8, 520.0], [53.9, 521.0], [54.0, 522.0], [54.1, 522.0], [54.2, 523.0], [54.3, 523.0], [54.4, 524.0], [54.5, 524.0], [54.6, 525.0], [54.7, 525.0], [54.8, 525.0], [54.9, 526.0], [55.0, 526.0], [55.1, 527.0], [55.2, 528.0], [55.3, 528.0], [55.4, 529.0], [55.5, 529.0], [55.6, 529.0], [55.7, 530.0], [55.8, 530.0], [55.9, 530.0], [56.0, 531.0], [56.1, 531.0], [56.2, 531.0], [56.3, 532.0], [56.4, 532.0], [56.5, 533.0], [56.6, 534.0], [56.7, 534.0], [56.8, 534.0], [56.9, 535.0], [57.0, 535.0], [57.1, 535.0], [57.2, 536.0], [57.3, 536.0], [57.4, 537.0], [57.5, 538.0], [57.6, 539.0], [57.7, 539.0], [57.8, 539.0], [57.9, 540.0], [58.0, 540.0], [58.1, 541.0], [58.2, 541.0], [58.3, 542.0], [58.4, 542.0], [58.5, 543.0], [58.6, 543.0], [58.7, 543.0], [58.8, 544.0], [58.9, 544.0], [59.0, 544.0], [59.1, 545.0], [59.2, 545.0], [59.3, 546.0], [59.4, 546.0], [59.5, 546.0], [59.6, 547.0], [59.7, 547.0], [59.8, 547.0], [59.9, 547.0], [60.0, 548.0], [60.1, 549.0], [60.2, 549.0], [60.3, 549.0], [60.4, 550.0], [60.5, 550.0], [60.6, 551.0], [60.7, 551.0], [60.8, 551.0], [60.9, 552.0], [61.0, 553.0], [61.1, 553.0], [61.2, 554.0], [61.3, 554.0], [61.4, 554.0], [61.5, 555.0], [61.6, 555.0], [61.7, 556.0], [61.8, 556.0], [61.9, 557.0], [62.0, 557.0], [62.1, 558.0], [62.2, 558.0], [62.3, 559.0], [62.4, 559.0], [62.5, 560.0], [62.6, 560.0], [62.7, 561.0], [62.8, 561.0], [62.9, 562.0], [63.0, 562.0], [63.1, 563.0], [63.2, 563.0], [63.3, 564.0], [63.4, 564.0], [63.5, 565.0], [63.6, 565.0], [63.7, 566.0], [63.8, 566.0], [63.9, 567.0], [64.0, 567.0], [64.1, 567.0], [64.2, 567.0], [64.3, 568.0], [64.4, 568.0], [64.5, 569.0], [64.6, 569.0], [64.7, 570.0], [64.8, 570.0], [64.9, 571.0], [65.0, 571.0], [65.1, 572.0], [65.2, 572.0], [65.3, 572.0], [65.4, 574.0], [65.5, 574.0], [65.6, 574.0], [65.7, 575.0], [65.8, 575.0], [65.9, 575.0], [66.0, 576.0], [66.1, 576.0], [66.2, 576.0], [66.3, 578.0], [66.4, 578.0], [66.5, 579.0], [66.6, 579.0], [66.7, 579.0], [66.8, 580.0], [66.9, 580.0], [67.0, 581.0], [67.1, 581.0], [67.2, 583.0], [67.3, 583.0], [67.4, 584.0], [67.5, 584.0], [67.6, 585.0], [67.7, 585.0], [67.8, 586.0], [67.9, 587.0], [68.0, 588.0], [68.1, 588.0], [68.2, 590.0], [68.3, 592.0], [68.4, 593.0], [68.5, 594.0], [68.6, 595.0], [68.7, 596.0], [68.8, 597.0], [68.9, 598.0], [69.0, 599.0], [69.1, 599.0], [69.2, 599.0], [69.3, 600.0], [69.4, 600.0], [69.5, 601.0], [69.6, 602.0], [69.7, 603.0], [69.8, 603.0], [69.9, 604.0], [70.0, 604.0], [70.1, 604.0], [70.2, 605.0], [70.3, 606.0], [70.4, 607.0], [70.5, 608.0], [70.6, 608.0], [70.7, 608.0], [70.8, 609.0], [70.9, 609.0], [71.0, 610.0], [71.1, 610.0], [71.2, 611.0], [71.3, 611.0], [71.4, 612.0], [71.5, 613.0], [71.6, 613.0], [71.7, 614.0], [71.8, 614.0], [71.9, 615.0], [72.0, 616.0], [72.1, 616.0], [72.2, 617.0], [72.3, 617.0], [72.4, 618.0], [72.5, 618.0], [72.6, 618.0], [72.7, 619.0], [72.8, 620.0], [72.9, 621.0], [73.0, 622.0], [73.1, 623.0], [73.2, 623.0], [73.3, 625.0], [73.4, 626.0], [73.5, 626.0], [73.6, 627.0], [73.7, 627.0], [73.8, 629.0], [73.9, 630.0], [74.0, 631.0], [74.1, 632.0], [74.2, 633.0], [74.3, 634.0], [74.4, 634.0], [74.5, 636.0], [74.6, 637.0], [74.7, 638.0], [74.8, 638.0], [74.9, 639.0], [75.0, 640.0], [75.1, 641.0], [75.2, 641.0], [75.3, 643.0], [75.4, 644.0], [75.5, 644.0], [75.6, 645.0], [75.7, 645.0], [75.8, 646.0], [75.9, 647.0], [76.0, 648.0], [76.1, 650.0], [76.2, 651.0], [76.3, 652.0], [76.4, 653.0], [76.5, 654.0], [76.6, 654.0], [76.7, 655.0], [76.8, 656.0], [76.9, 658.0], [77.0, 659.0], [77.1, 660.0], [77.2, 661.0], [77.3, 662.0], [77.4, 664.0], [77.5, 665.0], [77.6, 665.0], [77.7, 666.0], [77.8, 668.0], [77.9, 669.0], [78.0, 669.0], [78.1, 670.0], [78.2, 670.0], [78.3, 670.0], [78.4, 671.0], [78.5, 673.0], [78.6, 673.0], [78.7, 675.0], [78.8, 675.0], [78.9, 676.0], [79.0, 676.0], [79.1, 678.0], [79.2, 679.0], [79.3, 679.0], [79.4, 680.0], [79.5, 680.0], [79.6, 680.0], [79.7, 681.0], [79.8, 681.0], [79.9, 682.0], [80.0, 682.0], [80.1, 682.0], [80.2, 683.0], [80.3, 684.0], [80.4, 684.0], [80.5, 686.0], [80.6, 686.0], [80.7, 687.0], [80.8, 687.0], [80.9, 687.0], [81.0, 688.0], [81.1, 688.0], [81.2, 689.0], [81.3, 690.0], [81.4, 692.0], [81.5, 693.0], [81.6, 695.0], [81.7, 696.0], [81.8, 698.0], [81.9, 699.0], [82.0, 701.0], [82.1, 702.0], [82.2, 703.0], [82.3, 704.0], [82.4, 704.0], [82.5, 707.0], [82.6, 709.0], [82.7, 710.0], [82.8, 711.0], [82.9, 712.0], [83.0, 713.0], [83.1, 714.0], [83.2, 715.0], [83.3, 716.0], [83.4, 717.0], [83.5, 718.0], [83.6, 719.0], [83.7, 721.0], [83.8, 721.0], [83.9, 722.0], [84.0, 725.0], [84.1, 727.0], [84.2, 729.0], [84.3, 730.0], [84.4, 732.0], [84.5, 733.0], [84.6, 734.0], [84.7, 735.0], [84.8, 737.0], [84.9, 739.0], [85.0, 740.0], [85.1, 741.0], [85.2, 741.0], [85.3, 743.0], [85.4, 744.0], [85.5, 744.0], [85.6, 746.0], [85.7, 747.0], [85.8, 749.0], [85.9, 751.0], [86.0, 753.0], [86.1, 756.0], [86.2, 757.0], [86.3, 759.0], [86.4, 761.0], [86.5, 761.0], [86.6, 763.0], [86.7, 765.0], [86.8, 766.0], [86.9, 768.0], [87.0, 769.0], [87.1, 769.0], [87.2, 771.0], [87.3, 772.0], [87.4, 773.0], [87.5, 774.0], [87.6, 775.0], [87.7, 779.0], [87.8, 779.0], [87.9, 781.0], [88.0, 783.0], [88.1, 784.0], [88.2, 786.0], [88.3, 789.0], [88.4, 793.0], [88.5, 794.0], [88.6, 796.0], [88.7, 800.0], [88.8, 803.0], [88.9, 806.0], [89.0, 809.0], [89.1, 812.0], [89.2, 815.0], [89.3, 818.0], [89.4, 819.0], [89.5, 821.0], [89.6, 824.0], [89.7, 829.0], [89.8, 832.0], [89.9, 833.0], [90.0, 835.0], [90.1, 837.0], [90.2, 838.0], [90.3, 839.0], [90.4, 841.0], [90.5, 845.0], [90.6, 850.0], [90.7, 854.0], [90.8, 855.0], [90.9, 856.0], [91.0, 862.0], [91.1, 863.0], [91.2, 865.0], [91.3, 866.0], [91.4, 871.0], [91.5, 876.0], [91.6, 880.0], [91.7, 885.0], [91.8, 889.0], [91.9, 890.0], [92.0, 892.0], [92.1, 894.0], [92.2, 902.0], [92.3, 906.0], [92.4, 908.0], [92.5, 912.0], [92.6, 913.0], [92.7, 915.0], [92.8, 918.0], [92.9, 922.0], [93.0, 925.0], [93.1, 927.0], [93.2, 928.0], [93.3, 929.0], [93.4, 930.0], [93.5, 935.0], [93.6, 938.0], [93.7, 940.0], [93.8, 946.0], [93.9, 955.0], [94.0, 963.0], [94.1, 967.0], [94.2, 969.0], [94.3, 971.0], [94.4, 974.0], [94.5, 975.0], [94.6, 976.0], [94.7, 983.0], [94.8, 991.0], [94.9, 1007.0], [95.0, 1013.0], [95.1, 1019.0], [95.2, 1032.0], [95.3, 1039.0], [95.4, 1047.0], [95.5, 1047.0], [95.6, 1052.0], [95.7, 1060.0], [95.8, 1070.0], [95.9, 1086.0], [96.0, 1101.0], [96.1, 1103.0], [96.2, 1108.0], [96.3, 1108.0], [96.4, 1110.0], [96.5, 1113.0], [96.6, 1118.0], [96.7, 1126.0], [96.8, 1131.0], [96.9, 1137.0], [97.0, 1148.0], [97.1, 1152.0], [97.2, 1171.0], [97.3, 1190.0], [97.4, 1206.0], [97.5, 1215.0], [97.6, 1231.0], [97.7, 1246.0], [97.8, 1288.0], [97.9, 1367.0], [98.0, 1396.0], [98.1, 1406.0], [98.2, 1411.0], [98.3, 1439.0], [98.4, 1460.0], [98.5, 1479.0], [98.6, 1504.0], [98.7, 1522.0], [98.8, 1561.0], [98.9, 1730.0], [99.0, 1782.0], [99.1, 1791.0], [99.2, 1815.0], [99.3, 1857.0], [99.4, 1880.0], [99.5, 1888.0], [99.6, 1899.0], [99.7, 1907.0], [99.8, 1918.0], [99.9, 2133.0], [100.0, 5095.0]], "isOverall": false, "label": "Stress Test API Persediaan Request", "isController": false}], "supportsControllersDiscrimination": true, "maxX": 100.0, "title": "Response Time Percentiles"}},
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
        data: {"result": {"minY": 1.0, "minX": 200.0, "maxY": 2066.0, "series": [{"data": [[2100.0, 1.0], [2200.0, 1.0], [600.0, 820.0], [2600.0, 1.0], [700.0, 435.0], [800.0, 224.0], [200.0, 5.0], [900.0, 175.0], [1000.0, 73.0], [1100.0, 86.0], [300.0, 1071.0], [1200.0, 32.0], [5000.0, 4.0], [1300.0, 14.0], [1400.0, 33.0], [1500.0, 18.0], [400.0, 2066.0], [1600.0, 4.0], [1700.0, 13.0], [1800.0, 33.0], [1900.0, 15.0], [500.0, 1318.0], [2000.0, 3.0]], "isOverall": false, "label": "Stress Test API Persediaan Request", "isController": false}], "supportsControllersDiscrimination": true, "granularity": 100, "maxX": 5000.0, "title": "Response Time Distribution"}},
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
        data: {"result": {"minY": 93.0, "minX": 0.0, "ticks": [[0, "Requests having \nresponse time <= 500ms"], [1, "Requests having \nresponse time > 500ms and <= 1,500ms"], [2, "Requests having \nresponse time > 1,500ms"], [3, "Requests in error"]], "maxY": 3193.0, "series": [{"data": [[0.0, 3159.0]], "color": "#9ACD32", "isOverall": false, "label": "Requests having \nresponse time <= 500ms", "isController": false}, {"data": [[1.0, 3193.0]], "color": "yellow", "isOverall": false, "label": "Requests having \nresponse time > 500ms and <= 1,500ms", "isController": false}, {"data": [[2.0, 93.0]], "color": "orange", "isOverall": false, "label": "Requests having \nresponse time > 1,500ms", "isController": false}, {"data": [], "color": "#FF6347", "isOverall": false, "label": "Requests in error", "isController": false}], "supportsControllersDiscrimination": false, "maxX": 2.0, "title": "Synthetic Response Times Distribution"}},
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
        data: {"result": {"minY": 1.6666666666666667, "minX": 1.79595401E12, "maxY": 78.12781954887204, "series": [{"data": [[1.79595401E12, 5.311475409836065], [1.79595403E12, 22.98580121703855], [1.79595402E12, 12.828571428571426], [1.79595405E12, 43.10117647058826], [1.79595404E12, 33.22086956521731], [1.79595407E12, 63.56272727272725], [1.79595406E12, 52.74956970740099], [1.79595409E12, 78.12781954887204], [1.79595408E12, 72.20495710200197], [1.79595411E12, 1.6666666666666667], [1.7959541E12, 2.272727272727273]], "isOverall": false, "label": "API Persedian Stress Test", "isController": false}], "supportsControllersDiscrimination": false, "granularity": 10000, "maxX": 1.79595411E12, "title": "Active Threads Over Time"}},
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
        data: {"result": {"minY": 374.1014492753626, "minX": 1.0, "maxY": 1838.672413793103, "series": [{"data": [[2.0, 1079.0625], [3.0, 1098.2], [4.0, 472.875], [5.0, 465.57142857142856], [6.0, 417.38461538461536], [7.0, 485.0], [8.0, 510.235294117647], [9.0, 515.2857142857143], [10.0, 475.8846153846153], [11.0, 502.4761904761904], [12.0, 412.14285714285717], [13.0, 476.12121212121207], [14.0, 582.3333333333334], [15.0, 973.3703703703698], [16.0, 816.1764705882351], [17.0, 608.5882352941177], [18.0, 675.9615384615385], [19.0, 429.28260869565213], [20.0, 421.92727272727274], [21.0, 421.304347826087], [22.0, 441.3829787234044], [23.0, 377.8593749999999], [24.0, 771.357142857143], [25.0, 414.63768115942037], [26.0, 494.9807692307692], [27.0, 433.4307692307693], [28.0, 726.6060606060606], [29.0, 563.4218750000002], [30.0, 524.5], [31.0, 457.95312499999994], [32.0, 983.625], [33.0, 1200.96875], [34.0, 581.8041237113404], [35.0, 467.0909090909091], [36.0, 509.2875], [37.0, 473.35616438356163], [38.0, 456.329411764706], [39.0, 430.8023255813953], [40.0, 557.0987654320988], [41.0, 693.8799999999999], [42.0, 500.54666666666674], [43.0, 492.5232558139534], [44.0, 669.9318181818186], [45.0, 479.1896551724138], [46.0, 521.2972972972976], [47.0, 411.19819819819816], [48.0, 455.4285714285713], [49.0, 474.35833333333335], [50.0, 414.21052631578954], [51.0, 374.1014492753626], [52.0, 381.53676470588243], [53.0, 456.72727272727275], [54.0, 481.63247863247864], [55.0, 415.8972602739726], [56.0, 485.4867256637167], [57.0, 594.3493975903615], [58.0, 595.4000000000001], [59.0, 1838.672413793103], [60.0, 522.3265306122448], [61.0, 502.8417266187052], [62.0, 453.51304347826067], [63.0, 526.4525547445253], [64.0, 552.8053097345135], [65.0, 566.7941176470588], [66.0, 425.8030303030304], [67.0, 491.40277777777766], [68.0, 529.7131782945736], [69.0, 555.9926470588234], [70.0, 501.6299212598426], [71.0, 562.0105263157897], [72.0, 583.1133333333335], [73.0, 759.979381443299], [74.0, 606.2500000000001], [75.0, 669.0], [76.0, 1101.7714285714285], [77.0, 1011.8450704225354], [78.0, 651.4651162790699], [79.0, 649.3333333333333], [80.0, 776.3720930232557], [81.0, 739.1099999999998], [82.0, 733.8468468468468], [83.0, 702.4999999999998], [84.0, 1030.9885057471265], [85.0, 748.9612403100775], [86.0, 882.5], [1.0, 867.5]], "isOverall": false, "label": "Stress Test API Persediaan Request", "isController": false}, {"data": [[54.27649340574092, 575.2884406516645]], "isOverall": false, "label": "Stress Test API Persediaan Request-Aggregated", "isController": false}], "supportsControllersDiscrimination": true, "maxX": 86.0, "title": "Time VS Threads"}},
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
        data : {"result": {"minY": 129.0, "minX": 1.79595401E12, "maxY": 146168.4, "series": [{"data": [[1.79595401E12, 7673.3], [1.79595403E12, 62014.4], [1.79595402E12, 26415.4], [1.79595405E12, 106920.0], [1.79595404E12, 72329.1], [1.79595407E12, 138369.6], [1.79595406E12, 146168.4], [1.79595409E12, 117108.1], [1.79595408E12, 131953.8], [1.79595411E12, 377.4], [1.7959541E12, 1383.6]], "isOverall": false, "label": "Bytes received per second", "isController": false}, {"data": [[1.79595401E12, 2623.0], [1.79595403E12, 21199.0], [1.79595402E12, 9030.0], [1.79595405E12, 36550.0], [1.79595404E12, 24725.0], [1.79595407E12, 47300.0], [1.79595406E12, 49966.0], [1.79595409E12, 40033.0], [1.79595408E12, 45107.0], [1.79595411E12, 129.0], [1.7959541E12, 473.0]], "isOverall": false, "label": "Bytes sent per second", "isController": false}], "supportsControllersDiscrimination": false, "granularity": 10000, "maxX": 1.79595411E12, "title": "Bytes Throughput Over Time"}},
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
        data: {"result": {"minY": 445.75989672977653, "minX": 1.79595401E12, "maxY": 1609.6363636363637, "series": [{"data": [[1.79595401E12, 465.0327868852461], [1.79595403E12, 455.82555780933103], [1.79595402E12, 576.3714285714286], [1.79595405E12, 509.6000000000003], [1.79595404E12, 570.7982608695654], [1.79595407E12, 571.6036363636359], [1.79595406E12, 445.75989672977653], [1.79595409E12, 754.2406015037601], [1.79595408E12, 669.1191611058155], [1.79595411E12, 1230.3333333333333], [1.7959541E12, 1609.6363636363637]], "isOverall": false, "label": "Stress Test API Persediaan Request", "isController": false}], "supportsControllersDiscrimination": true, "granularity": 10000, "maxX": 1.79595411E12, "title": "Response Time Over Time"}},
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
        data: {"result": {"minY": 445.7555938037862, "minX": 1.79595401E12, "maxY": 1609.6363636363637, "series": [{"data": [[1.79595401E12, 465.0327868852461], [1.79595403E12, 455.82352941176475], [1.79595402E12, 576.3666666666667], [1.79595405E12, 509.5988235294111], [1.79595404E12, 570.7982608695654], [1.79595407E12, 571.6036363636359], [1.79595406E12, 445.7555938037862], [1.79595409E12, 754.2406015037601], [1.79595408E12, 669.117254528122], [1.79595411E12, 1230.3333333333333], [1.7959541E12, 1609.6363636363637]], "isOverall": false, "label": "Stress Test API Persediaan Request", "isController": false}], "supportsControllersDiscrimination": true, "granularity": 10000, "maxX": 1.79595411E12, "title": "Latencies Over Time"}},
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
        data: {"result": {"minY": 1.8855421686747007, "minX": 1.79595401E12, "maxY": 582.4545454545454, "series": [{"data": [[1.79595401E12, 19.049180327868857], [1.79595403E12, 5.4442190669371175], [1.79595402E12, 15.138095238095232], [1.79595405E12, 2.4341176470588235], [1.79595404E12, 7.478260869565223], [1.79595407E12, 4.066363636363638], [1.79595406E12, 1.8855421686747007], [1.79595409E12, 7.735767991407079], [1.79595408E12, 6.064823641563394], [1.79595411E12, 390.0], [1.7959541E12, 582.4545454545454]], "isOverall": false, "label": "Stress Test API Persediaan Request", "isController": false}], "supportsControllersDiscrimination": true, "granularity": 10000, "maxX": 1.79595411E12, "title": "Connect Time Over Time"}},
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
        data: {"result": {"minY": 271.0, "minX": 1.79595401E12, "maxY": 5095.0, "series": [{"data": [[1.79595401E12, 1304.0], [1.79595403E12, 1277.0], [1.79595402E12, 1641.0], [1.79595405E12, 1142.0], [1.79595404E12, 2278.0], [1.79595407E12, 2020.0], [1.79595406E12, 1161.0], [1.79595409E12, 5095.0], [1.79595408E12, 1988.0], [1.79595411E12, 1452.0], [1.7959541E12, 2614.0]], "isOverall": false, "label": "Max", "isController": false}, {"data": [[1.79595401E12, 315.0], [1.79595403E12, 303.0], [1.79595402E12, 271.0], [1.79595405E12, 308.0], [1.79595404E12, 325.0], [1.79595407E12, 314.0], [1.79595406E12, 305.0], [1.79595409E12, 367.0], [1.79595408E12, 364.0], [1.79595411E12, 993.0], [1.7959541E12, 1083.0]], "isOverall": false, "label": "Min", "isController": false}, {"data": [[1.79595401E12, 666.2], [1.79595403E12, 714.200000000001], [1.79595402E12, 868.4000000000001], [1.79595405E12, 697.9], [1.79595404E12, 862.0], [1.79595407E12, 665.0], [1.79595406E12, 577.4000000000001], [1.79595409E12, 957.200000000001], [1.79595408E12, 1013.0], [1.79595411E12, 1452.0], [1.7959541E12, 2517.8]], "isOverall": false, "label": "90th percentile", "isController": false}, {"data": [[1.79595401E12, 1304.0], [1.79595403E12, 893.9000000000001], [1.79595402E12, 1614.8599999999976], [1.79595405E12, 818.0], [1.79595404E12, 1435.96], [1.79595407E12, 1904.0], [1.79595406E12, 662.8499999999995], [1.79595409E12, 1490.8799999999978], [1.79595408E12, 1520.5], [1.79595411E12, 1452.0], [1.7959541E12, 2614.0]], "isOverall": false, "label": "99th percentile", "isController": false}, {"data": [[1.79595401E12, 407.0], [1.79595403E12, 413.0], [1.79595402E12, 469.0], [1.79595405E12, 482.0], [1.79595404E12, 487.0], [1.79595407E12, 491.0], [1.79595406E12, 416.0], [1.79595409E12, 691.0], [1.79595408E12, 575.0], [1.79595411E12, 1246.0], [1.7959541E12, 1477.0]], "isOverall": false, "label": "Median", "isController": false}, {"data": [[1.79595401E12, 805.8999999999999], [1.79595403E12, 837.3], [1.79595402E12, 1212.0], [1.79595405E12, 737.0], [1.79595404E12, 1225.199999999999], [1.79595407E12, 1780.6500000000003], [1.79595406E12, 607.0], [1.79595409E12, 1109.0], [1.79595408E12, 1134.0], [1.79595411E12, 1452.0], [1.7959541E12, 2614.0]], "isOverall": false, "label": "95th percentile", "isController": false}], "supportsControllersDiscrimination": false, "granularity": 10000, "maxX": 1.79595411E12, "title": "Response Time Percentiles Over Time (successful requests only)"}},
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
    data: {"result": {"minY": 354.0, "minX": 1.0, "maxY": 1477.0, "series": [{"data": [[2.0, 1346.0], [5.0, 357.0], [7.0, 417.0], [8.0, 426.0], [12.0, 472.0], [13.0, 912.5], [14.0, 380.5], [15.0, 718.0], [17.0, 439.0], [18.0, 461.5], [21.0, 513.0], [24.0, 500.0], [25.0, 413.0], [29.0, 363.0], [30.0, 704.0], [31.0, 1396.0], [35.0, 689.0], [41.0, 354.0], [40.0, 843.0], [42.0, 749.5], [45.0, 371.0], [44.0, 429.5], [47.0, 409.0], [46.0, 617.5], [48.0, 725.0], [51.0, 525.5], [55.0, 410.0], [54.0, 662.0], [57.0, 482.0], [59.0, 439.0], [63.0, 449.5], [73.0, 487.0], [75.0, 659.0], [77.0, 593.5], [79.0, 504.0], [83.0, 461.0], [87.0, 489.0], [85.0, 529.0], [89.0, 491.0], [94.0, 430.0], [92.0, 714.5], [98.0, 607.0], [97.0, 908.0], [100.0, 551.5], [106.0, 451.0], [105.0, 802.0], [108.0, 585.0], [113.0, 447.5], [114.0, 506.0], [115.0, 700.0], [119.0, 454.0], [121.0, 537.5], [123.0, 557.0], [127.0, 405.0], [125.0, 422.0], [124.0, 495.5], [130.0, 708.0], [142.0, 543.0], [138.0, 625.5], [139.0, 757.0], [146.0, 373.5], [148.0, 436.5], [150.0, 499.0], [144.0, 594.0], [156.0, 503.5], [1.0, 1477.0]], "isOverall": false, "label": "Successes", "isController": false}], "supportsControllersDiscrimination": false, "granularity": 1000, "maxX": 156.0, "title": "Response Time Vs Request"}},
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
    data: {"result": {"minY": 354.0, "minX": 1.0, "maxY": 1477.0, "series": [{"data": [[2.0, 1346.0], [5.0, 357.0], [7.0, 417.0], [8.0, 426.0], [12.0, 472.0], [13.0, 912.5], [14.0, 380.5], [15.0, 718.0], [17.0, 439.0], [18.0, 461.5], [21.0, 513.0], [24.0, 500.0], [25.0, 413.0], [29.0, 363.0], [30.0, 704.0], [31.0, 1396.0], [35.0, 689.0], [41.0, 354.0], [40.0, 843.0], [42.0, 749.5], [45.0, 371.0], [44.0, 429.5], [47.0, 409.0], [46.0, 617.5], [48.0, 725.0], [51.0, 525.5], [55.0, 410.0], [54.0, 662.0], [57.0, 482.0], [59.0, 439.0], [63.0, 449.5], [73.0, 487.0], [75.0, 659.0], [77.0, 593.5], [79.0, 504.0], [83.0, 461.0], [87.0, 489.0], [85.0, 529.0], [89.0, 491.0], [94.0, 430.0], [92.0, 714.5], [98.0, 607.0], [97.0, 908.0], [100.0, 551.5], [106.0, 451.0], [105.0, 802.0], [108.0, 585.0], [113.0, 447.5], [114.0, 506.0], [115.0, 700.0], [119.0, 454.0], [121.0, 537.5], [123.0, 557.0], [127.0, 405.0], [125.0, 422.0], [124.0, 495.5], [130.0, 708.0], [142.0, 543.0], [138.0, 625.5], [139.0, 757.0], [146.0, 373.5], [148.0, 436.5], [150.0, 499.0], [144.0, 594.0], [156.0, 503.5], [1.0, 1477.0]], "isOverall": false, "label": "Successes", "isController": false}], "supportsControllersDiscrimination": false, "granularity": 1000, "maxX": 156.0, "title": "Latencies Vs Request"}},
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
        data: {"result": {"minY": 0.2, "minX": 1.79595401E12, "maxY": 117.2, "series": [{"data": [[1.79595401E12, 6.9], [1.79595403E12, 50.3], [1.79595402E12, 22.0], [1.79595405E12, 86.0], [1.79595404E12, 58.5], [1.79595407E12, 111.0], [1.79595406E12, 117.2], [1.79595409E12, 85.5], [1.79595408E12, 105.9], [1.79595411E12, 0.2], [1.7959541E12, 1.0]], "isOverall": false, "label": "hitsPerSecond", "isController": false}], "supportsControllersDiscrimination": false, "granularity": 10000, "maxX": 1.79595411E12, "title": "Hits Per Second"}},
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
        data: {"result": {"minY": 0.3, "minX": 1.79595401E12, "maxY": 116.2, "series": [{"data": [[1.79595401E12, 6.1], [1.79595403E12, 49.3], [1.79595402E12, 21.0], [1.79595405E12, 85.0], [1.79595404E12, 57.5], [1.79595407E12, 110.0], [1.79595406E12, 116.2], [1.79595409E12, 93.1], [1.79595408E12, 104.9], [1.79595411E12, 0.3], [1.7959541E12, 1.1]], "isOverall": false, "label": "200", "isController": false}], "supportsControllersDiscrimination": false, "granularity": 10000, "maxX": 1.79595411E12, "title": "Codes Per Second"}},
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
        data: {"result": {"minY": 0.3, "minX": 1.79595401E12, "maxY": 116.2, "series": [{"data": [[1.79595401E12, 6.1], [1.79595403E12, 49.3], [1.79595402E12, 21.0], [1.79595405E12, 85.0], [1.79595404E12, 57.5], [1.79595407E12, 110.0], [1.79595406E12, 116.2], [1.79595409E12, 93.1], [1.79595408E12, 104.9], [1.79595411E12, 0.3], [1.7959541E12, 1.1]], "isOverall": false, "label": "Stress Test API Persediaan Request-success", "isController": false}], "supportsControllersDiscrimination": true, "granularity": 10000, "maxX": 1.79595411E12, "title": "Transactions Per Second"}},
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
        data: {"result": {"minY": 0.3, "minX": 1.79595401E12, "maxY": 116.2, "series": [{"data": [[1.79595401E12, 6.1], [1.79595403E12, 49.3], [1.79595402E12, 21.0], [1.79595405E12, 85.0], [1.79595404E12, 57.5], [1.79595407E12, 110.0], [1.79595406E12, 116.2], [1.79595409E12, 93.1], [1.79595408E12, 104.9], [1.79595411E12, 0.3], [1.7959541E12, 1.1]], "isOverall": false, "label": "Transaction-success", "isController": false}, {"data": [], "isOverall": false, "label": "Transaction-failure", "isController": false}], "supportsControllersDiscrimination": true, "granularity": 10000, "maxX": 1.79595411E12, "title": "Total Transactions Per Second"}},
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

