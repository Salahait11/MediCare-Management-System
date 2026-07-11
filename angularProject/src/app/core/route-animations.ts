import {
  animate,
  group,
  query,
  style,
  transition,
  trigger
} from '@angular/animations';

/** Smooth fade + slight vertical slide between routes */
export const routeAnimations = trigger('routeAnimations', [
  transition('* <=> *', [
    query(
      ':enter, :leave',
      style({
        position: 'absolute',
        left: 0,
        right: 0,
        width: '100%'
      }),
      { optional: true }
    ),
    group([
      query(
        ':leave',
        [
          style({ opacity: 1, transform: 'translateY(0)' }),
          animate(
            '180ms ease-out',
            style({ opacity: 0, transform: 'translateY(10px)' })
          )
        ],
        { optional: true }
      ),
      query(
        ':enter',
        [
          style({ opacity: 0, transform: 'translateY(12px)' }),
          animate(
            '260ms 40ms ease-out',
            style({ opacity: 1, transform: 'translateY(0)' })
          )
        ],
        { optional: true }
      )
    ])
  ])
]);
